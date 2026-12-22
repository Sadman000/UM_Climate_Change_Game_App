package com.appengers.climatechangegameapp.ui.radar;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.data.model.ReportData;
import com.appengers.climatechangegameapp.data.model.ReportLocation;
import com.appengers.climatechangegameapp.data.enums.ReportStatus;

import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.overlay.Polygon;

import java.util.Arrays;
import java.util.List;


public final class HazardMapMarkerHelper {

    public static final double UM_CENTER_LAT = 3.1209;
    public static final double UM_CENTER_LNG = 101.6538;
    public static final double UM_MIN_LAT = 3.108;
    public static final double UM_MAX_LAT = 3.136;
    public static final double UM_MIN_LNG = 101.640;
    public static final double UM_MAX_LNG = 101.668;

    private HazardMapMarkerHelper() {}

    @NonNull
    public static BitmapDrawable createPinDrawable(@NonNull Context context,
                                                   @NonNull ReportData report) {
        float density = context.getResources().getDisplayMetrics().density;
        @ColorInt int accentColor = resolveSeverityColor(report);

        float circleRadius = 18f * density;
        float haloRadius = 24f * density;
        int size = Math.round(haloRadius * 2f);

        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        float cx = size / 2f;
        float cy = size / 2f;

        // the halo (sopft)
        Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        haloPaint.setColor(ColorUtils.setAlphaComponent(accentColor, 55));
        canvas.drawCircle(cx, cy, haloRadius, haloPaint);

        // white ring + hazard
        Paint whiteRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        whiteRingPaint.setColor(Color.WHITE);
        canvas.drawCircle(cx, cy, circleRadius + 2.5f * density, whiteRingPaint);

        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setColor(accentColor);
        canvas.drawCircle(cx, cy, circleRadius, fillPaint);

        // glyph insd the circl
        Drawable warningDrawable = ContextCompat.getDrawable(context, R.drawable.ic_warning);
        if (warningDrawable != null) {
            warningDrawable = warningDrawable.mutate();
            warningDrawable.setTint(Color.WHITE);
            int iconHalf = Math.round(10f * density);
            warningDrawable.setBounds(
                    Math.round(cx) - iconHalf,
                    Math.round(cy - 1f * density) - iconHalf,
                    Math.round(cx) + iconHalf,
                    Math.round(cy - 1f * density) + iconHalf);
            warningDrawable.draw(canvas);
        }

        return new BitmapDrawable(context.getResources(), bitmap);
    }

    @Nullable
    public static Polygon buildWarningCircle(@NonNull ReportData report) {
        ReportStatus status = report.getStatusEnum();
        if (status == ReportStatus.RESOLVED || status == ReportStatus.REJECTED) {
            return null;
        }
        ReportLocation loc = report.getLocation();
        if (loc == null || (loc.getLatitude() == 0.0 && loc.getLongitude() == 0.0)) {
            return null;
        }

        @ColorInt int accentColor = resolveSeverityColor(report);
        double radiusMeters = resolveWarningRadiusMeters(report);

        Polygon circle = new Polygon();
        circle.setPoints(Polygon.pointsAsCircle(new GeoPoint(loc.getLatitude(), loc.getLongitude()), radiusMeters));
        circle.getFillPaint().setColor(ColorUtils.setAlphaComponent(accentColor, 46));
        circle.getOutlinePaint().setColor(ColorUtils.setAlphaComponent(accentColor, 200));
        circle.getOutlinePaint().setStrokeWidth(3.5f);
        circle.setInfoWindow(null);
        return circle;
    }

    @NonNull
    public static Polygon buildUmBoundaryOverlay(@NonNull Context context) {
        List<GeoPoint> boundaryPoints = Arrays.asList(
                new GeoPoint(UM_MAX_LAT, UM_MIN_LNG),
                new GeoPoint(UM_MAX_LAT, UM_MAX_LNG),
                new GeoPoint(UM_MIN_LAT, UM_MAX_LNG),
                new GeoPoint(UM_MIN_LAT, UM_MIN_LNG)
        );
        @ColorInt int primary = ContextCompat.getColor(context, R.color.primary);
        Polygon poly = new Polygon();
        poly.setPoints(boundaryPoints);
        poly.getFillPaint().setColor(ColorUtils.setAlphaComponent(primary, 12));
        poly.getOutlinePaint().setColor(ColorUtils.setAlphaComponent(primary, 130));
        poly.getOutlinePaint().setStrokeWidth(3f);
        poly.getOutlinePaint().setPathEffect(new DashPathEffect(new float[]{14f, 10f}, 0f));
        poly.setInfoWindow(null);
        return poly;
    }

    @ColorInt
    public static int resolveSeverityColor(@NonNull ReportData report) {
        ReportStatus status = report.getStatusEnum();
        if (status == ReportStatus.RESOLVED) {
            return Color.parseColor("#10B981");
        }
        if (status == ReportStatus.PENDING_VERIFICATION) {
            return Color.parseColor("#F59E0B");
        }
        String sev = report.getSeverity();
        if ("high".equalsIgnoreCase(sev) || "severe".equalsIgnoreCase(sev)) {
            return Color.parseColor("#DC2626");
        }
        if ("low".equalsIgnoreCase(sev)) {
            return Color.parseColor("#0284C7");
        }
        return Color.parseColor("#D97706");
    }

    private static double resolveWarningRadiusMeters(@NonNull ReportData report) {
        String sev = report.getSeverity();
        if ("high".equalsIgnoreCase(sev) || "severe".equalsIgnoreCase(sev)) {
            return 110.0;
        }
        if ("low".equalsIgnoreCase(sev)) {
            return 55.0;
        }
        return 80.0;
    }
}
