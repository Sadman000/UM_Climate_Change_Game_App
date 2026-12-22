package com.appengers.climatechangegameapp.ui.radar;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.core.graphics.ColorUtils;

import com.appengers.climatechangegameapp.data.model.QuakeEventModel;

import java.util.Locale;

public final class QuakeMapMarkerHelper {

    public static final double MY_CENTER_LAT = 4.2105;
    public static final double MY_CENTER_LNG = 108.9758;
    public static final double REGIONAL_ZOOM = 5.4;

    public static final double GLOBAL_ZOOM = 3.2;

    private QuakeMapMarkerHelper() {}

    @NonNull
    public static BitmapDrawable createQuakePinDrawable(@NonNull Context context, @NonNull QuakeEventModel event) {
        float density = context.getResources().getDisplayMetrics().density;
        double mag = event.getMagnitude() != null ? event.getMagnitude().getValue() : 0.0;
        boolean tsunami = event.isTsunamiAlert();

        @ColorInt int accentColor = resolveMagnitudeColor(mag);
        float circleRadius = resolveCircleRadiusDp(mag) * density;
        float haloRadius = circleRadius + 6f * density;
        float size = (haloRadius + 4f * density) * 2f;

        Bitmap bitmap = Bitmap.createBitmap(
                Math.round(size), Math.round(size), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        float cx = size / 2f;
        float cy = size / 2f;

        Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        haloPaint.setColor(ColorUtils.setAlphaComponent(accentColor, 55));
        canvas.drawCircle(cx, cy, haloRadius, haloPaint);

        if (tsunami) {
            Paint tsunamiRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            tsunamiRingPaint.setStyle(Paint.Style.STROKE);
            tsunamiRingPaint.setStrokeWidth(2f * density);
            tsunamiRingPaint.setColor(Color.parseColor("#DC2626"));
            canvas.drawCircle(cx, cy, haloRadius - 1f * density, tsunamiRingPaint);
        }

        Paint whiteRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        whiteRingPaint.setColor(Color.WHITE);
        canvas.drawCircle(cx, cy, circleRadius + 2.2f * density, whiteRingPaint);

        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setColor(accentColor);
        canvas.drawCircle(cx, cy, circleRadius, fillPaint);

        String magText = String.format(Locale.US, "%.1f", mag);
        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(11.5f * density);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        textPaint.setTextAlign(Paint.Align.CENTER);
        float textY = cy - (textPaint.descent() + textPaint.ascent()) / 2f;
        canvas.drawText(magText, cx, textY, textPaint);

        if (tsunami) {
            float badgeRadius = 7.5f * density;
            float angle = (float) (-Math.PI / 4.0);
            float bx = cx + (float) Math.cos(angle) * (circleRadius + 1f * density);
            float by = cy + (float) Math.sin(angle) * (circleRadius + 1f * density);

            canvas.drawCircle(bx, by, badgeRadius + 1.5f * density, whiteRingPaint);

            Paint badgeBg = new Paint(Paint.ANTI_ALIAS_FLAG);
            badgeBg.setColor(Color.parseColor("#DC2626"));
            canvas.drawCircle(bx, by, badgeRadius, badgeBg);

            Paint exclPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            exclPaint.setColor(Color.WHITE);
            exclPaint.setTextSize(10f * density);
            exclPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            exclPaint.setTextAlign(Paint.Align.CENTER);
            Rect bounds = new Rect();
            exclPaint.getTextBounds("!", 0, 1, bounds);
            float exclY = by - (exclPaint.descent() + exclPaint.ascent()) / 2f;
            canvas.drawText("!", bx, exclY, exclPaint);
        }

        return new BitmapDrawable(context.getResources(), bitmap);
    }

    @ColorInt
    public static int resolveMagnitudeColor(double magnitude) {
        if (magnitude >= 6.0) {
            return Color.parseColor("#DC2626");
        }
        if (magnitude >= 5.0) {
            return Color.parseColor("#D97706");
        }
        return Color.parseColor("#0284C7");
    }

    private static float resolveCircleRadiusDp(double magnitude) {
        if (magnitude >= 6.0) {
            return 20f;
        }
        if (magnitude >= 5.0) {
            return 17.5f;
        }
        return 15.5f;
    }
}
