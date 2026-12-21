package com.appengers.climatechangegameapp.services.ml;

import android.app.ActivityManager;
import android.content.Context;
import android.graphics.Bitmap;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.appengers.climatechangegameapp.ml.FloodWaterSegInt8;
import com.appengers.climatechangegameapp.ml.FloodclassifierSceneClsInt8;
import com.appengers.climatechangegameapp.utils.CrashlyticsManager;

import org.tensorflow.lite.DataType;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;

import java.io.IOException;
import java.util.Locale;

/**
 * two-stage on device tflite flood detector
 * min specs: 4gb ram
 * it runs two sequential thing:
 * 1. FloodClassifierSceneClsInt8 ([1, 3, 224, 224] -> [dry_outdoor, flood_outdoor, indoor_irrelevant, normal_water])
 * 2. FloodWaterSegInt8 ([1, 3, 512, 512] -> YOLO segmentation confirmation of floodwater area)
 */
public class FloodMlDetector {

    private static final String TAG = "FLOOD_ML_DETECTOR";

    private static final long MIN_RAM_4GB_DEVICE_BYTES = 3584L * 1024L * 1024L;

    private static final int CLS_INPUT_SIZE = 224;
    private static final int SEG_INPUT_SIZE = 512;
    private static final int SEG_ANCHORS = 5376;
    private static final int SEG_MASK_CHANNELS = 32;
    private static final int SEG_PROTO_SIZE = 128;

    private static final int IDX_FLOOD_OUTDOOR = 1;
    private static final float SCENE_CONF_THRESHOLD = 0.50f;
    private static final float WATER_SCORE_THRESHOLD = 0.35f;
    private static final float WATER_MIN_COVERAGE_PERCENT = 2.0f;

    private static final String[] SCENE_LABELS = {
            "dry_outdoor",
            "flood_outdoor",
            "indoor_irrelevant",
            "normal_water"
    };

    private final Context appContext;
    @Nullable
    private FloodclassifierSceneClsInt8 sceneModel;
    @Nullable
    private FloodWaterSegInt8 segModel;

    public FloodMlDetector(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
    }

    public static double getTotalRamGb(@NonNull Context context) {
        ActivityManager am = (ActivityManager) context.getApplicationContext().getSystemService(Context.ACTIVITY_SERVICE);
        if (am == null) return 0.0;
        ActivityManager.MemoryInfo memInfo = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(memInfo);
        return memInfo.totalMem / (1024.0 * 1024.0 * 1024.0);
    }

    public static boolean isDeviceEligibleForLocalMl(@NonNull Context context) {
        ActivityManager am = (ActivityManager) context.getApplicationContext().getSystemService(Context.ACTIVITY_SERVICE);
        if (am == null) return false;
        ActivityManager.MemoryInfo memInfo = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(memInfo);
        return memInfo.totalMem >= MIN_RAM_4GB_DEVICE_BYTES;
    }

    public synchronized boolean warmUp() {
        try {
            ensureModelsLoaded();
            return true;
        } catch (IOException e) {
            CrashlyticsManager.logException(TAG, "TFLite flood models failed to load :c", e);
            return false;
        }
    }

    @NonNull
    public synchronized Result analyzeFrame(@NonNull Bitmap frame) {
        try {
            ensureModelsLoaded();
            if (sceneModel == null || segModel == null) {
                return Result.error("Local ML unavailable, server will assume verification");
            }

            // the stage classifier
            TensorBuffer clsInput = bitmapToNchwFloatTensor(frame, CLS_INPUT_SIZE);
            FloodclassifierSceneClsInt8.Outputs clsOutputs = sceneModel.process(clsInput);
            float[] clsProbs = clsOutputs.getOutputFeature0AsTensorBuffer().getFloatArray();

            int bestClass = 0;
            float bestProb = -1f;
            for (int i = 0; i < Math.min(clsProbs.length, SCENE_LABELS.length); i++) {
                if (clsProbs[i] > bestProb) {
                    bestProb = clsProbs[i];
                    bestClass = i;
                }
            }

            String sceneLabel = SCENE_LABELS[bestClass];
            if (bestClass != IDX_FLOOD_OUTDOOR || bestProb < SCENE_CONF_THRESHOLD) {
                return new Result(
                        false,
                        sceneLabel,
                        bestProb,
                        false,
                        0f,
                        0f,
                        buildNonFloodGuidance(sceneLabel, bestProb)
                );
            }

            // water segmentation
            TensorBuffer segInput = bitmapToNchwFloatTensor(frame, SEG_INPUT_SIZE);
            FloodWaterSegInt8.Outputs segOutputs = segModel.process(segInput);
            float[] out0 = segOutputs.getOutputFeature0AsTensorBuffer().getFloatArray();
            float[] out1 = segOutputs.getOutputFeature1AsTensorBuffer().getFloatArray();

            int bestAnchor = -1;
            float bestWaterScore = -1f;
            int scoreRowOffset = 4 * SEG_ANCHORS;
            if (out0.length >= (5 + SEG_MASK_CHANNELS) * SEG_ANCHORS) {
                for (int i = 0; i < SEG_ANCHORS; i++) {
                    float rawScore = out0[scoreRowOffset + i];
                    float score = (rawScore < 0f || rawScore > 1f) ? sigmoid(rawScore) : rawScore;
                    if (score > bestWaterScore) {
                        bestWaterScore = score;
                        bestAnchor = i;
                    }
                }
            }

            if (bestAnchor < 0 || bestWaterScore < WATER_SCORE_THRESHOLD) {
                return new Result(
                        false,
                        sceneLabel,
                        bestProb,
                        false,
                        Math.max(0f, bestWaterScore),
                        0f,
                        "Flooded scene suspected, move closer to visible water to confirm!!"
                );
            }

            float coveragePercent = computeMaskCoveragePercent(out0, out1, bestAnchor);
            boolean waterDetected = coveragePercent >= WATER_MIN_COVERAGE_PERCENT;
            String message = waterDetected
                    ? String.format(Locale.getDefault(),
                    "Flood detected (%.0f%% confidence, %.1f%% water) — ready to record",
                    bestWaterScore * 100f, coveragePercent)
                    : "Flood water region too small! point camera clearly at the flooded area";

            return new Result(
                    waterDetected,
                    sceneLabel,
                    bestProb,
                    waterDetected,
                    bestWaterScore,
                    coveragePercent,
                    message
            );
        } catch (Throwable t) {
            CrashlyticsManager.logException(TAG, "Local TFLite flood inference failed", t);
            return Result.error("local ml check skipped! reason:  " + t.getMessage());
        }
    }

    private float computeMaskCoveragePercent(@NonNull float[] out0,
                                             @NonNull float[] protos,
                                             int anchorIdx) {
        if (protos.length < SEG_MASK_CHANNELS * SEG_PROTO_SIZE * SEG_PROTO_SIZE) {
            return 0f;
        }

        float cx = out0[anchorIdx];
        float cy = out0[SEG_ANCHORS + anchorIdx];
        float bw = out0[2 * SEG_ANCHORS + anchorIdx];
        float bh = out0[3 * SEG_ANCHORS + anchorIdx];

        boolean normalized = Math.max(Math.max(Math.abs(cx), Math.abs(cy)), Math.max(Math.abs(bw), Math.abs(bh))) <= 1.5f;
        float scale = normalized ? SEG_PROTO_SIZE : (SEG_PROTO_SIZE / (float) SEG_INPUT_SIZE);

        float cxScaled = cx * scale;
        float cyScaled = cy * scale;
        float halfW = (bw * scale) * 0.5f;
        float halfH = (bh * scale) * 0.5f;

        int x1 = Math.max(0, (int) Math.floor(cxScaled - halfW));
        int y1 = Math.max(0, (int) Math.floor(cyScaled - halfH));
        int x2 = Math.min(SEG_PROTO_SIZE - 1, (int) Math.ceil(cxScaled + halfW));
        int y2 = Math.min(SEG_PROTO_SIZE - 1, (int) Math.ceil(cyScaled + halfH));

        if (x2 < x1 || y2 < y1) {
            x1 = 0;
            y1 = 0;
            x2 = SEG_PROTO_SIZE - 1;
            y2 = SEG_PROTO_SIZE - 1;
        }

        float[] coeffs = new float[SEG_MASK_CHANNELS];
        for (int m = 0; m < SEG_MASK_CHANNELS; m++) {
            coeffs[m] = out0[(5 + m) * SEG_ANCHORS + anchorIdx];
        }

        int planeSize = SEG_PROTO_SIZE * SEG_PROTO_SIZE;
        int waterPixels = 0;
        for (int y = y1; y <= y2; y++) {
            int rowOffset = y * SEG_PROTO_SIZE;
            for (int x = x1; x <= x2; x++) {
                float logit = 0f;
                int pixIdx = rowOffset + x;
                for (int m = 0; m < SEG_MASK_CHANNELS; m++) {
                    logit += coeffs[m] * protos[m * planeSize + pixIdx];
                }
                if (sigmoid(logit) > 0.5f) {
                    waterPixels++;
                }
            }
        }
        return (waterPixels * 100f) / (float) planeSize;
    }

    /**
     * hewwo, im da dev, and im going to let u in on som knowledge!
     * what this function does? it converts the bitmap into a tensorbuffer!
     * why though, cant an image just pass or u convert to a buffer directly? no, because the model require a specific input size and shape!
     */
    @NonNull
    private static TensorBuffer bitmapToNchwFloatTensor(@NonNull Bitmap source, int targetSize) {
        Bitmap scaled = (source.getWidth() == targetSize && source.getHeight() == targetSize)
                ? source
                : Bitmap.createScaledBitmap(source, targetSize, targetSize, true);

        int hw = targetSize * targetSize;
        int[] pixels = new int[hw];
        scaled.getPixels(pixels, 0, targetSize, 0, 0, targetSize, targetSize);
        if (scaled != source) {
            scaled.recycle();
        }

        float[] nchw = new float[3 * hw];
        for (int i = 0; i < hw; i++) {
            int argb = pixels[i];
            nchw[i] = ((argb >> 16) & 0xFF) / 255.0f;
            nchw[hw + i] = ((argb >> 8) & 0xFF) / 255.0f;
            nchw[2 * hw + i] = (argb & 0xFF) / 255.0f;
        }

        TensorBuffer tensor = TensorBuffer.createFixedSize(new int[]{1, 3, targetSize, targetSize}, DataType.FLOAT32);
        tensor.loadArray(nchw);
        return tensor;
    }

    private static float sigmoid(float x) {
        return (float) (1.0 / (1.0 + Math.exp(-x)));
    }

    @NonNull
    private static String buildNonFloodGuidance(@NonNull String label, float conf) {
        switch (label) {
            case "indoor_irrelevant":
                return "Indoor scene detected — point camera outdoors at the flood!";
            case "normal_water":
                return "Normal waterway detected — aim at road/area flooding!";
            case "dry_outdoor":
                return "No floodwater detected yet — aim clearly at floodwater!";
            default:
                return String.format(Locale.getDefault(), "Scanning scene (%s %.0f%%)...", label, conf * 100f);
        }
    }

    private void ensureModelsLoaded() throws IOException {
        if (sceneModel == null) {
            sceneModel = FloodclassifierSceneClsInt8.newInstance(appContext);
        }
        if (segModel == null) {
            segModel = FloodWaterSegInt8.newInstance(appContext);
        }
    }

    public synchronized void close() {
        if (sceneModel != null) {
            try {
                sceneModel.close();
            } catch (Exception ignored) {}
            sceneModel = null;
        }
        if (segModel != null) {
            try {
                segModel.close();
            } catch (Exception ignored) {}
            segModel = null;
        }
    }

    public static final class Result {
        public final boolean floodDetected;
        @NonNull
        public final String sceneLabel;
        public final float sceneConfidence;
        public final boolean waterDetected;
        public final float waterConfidence;
        public final float waterCoveragePercent;
        @NonNull
        public final String guidanceMessage;

        public Result(boolean floodDetected, @NonNull String sceneLabel, float sceneConfidence, boolean waterDetected, float waterConfidence, float waterCoveragePercent, @NonNull String guidanceMessage) {
            this.floodDetected = floodDetected;
            this.sceneLabel = sceneLabel;
            this.sceneConfidence = sceneConfidence;
            this.waterDetected = waterDetected;
            this.waterConfidence = waterConfidence;
            this.waterCoveragePercent = waterCoveragePercent;
            this.guidanceMessage = guidanceMessage;
        }

        @NonNull
        static Result error(@NonNull String message) {
            return new Result(false, "error", 0f, false, 0f, 0f, message);
        }
    }
}
