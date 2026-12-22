package com.appengers.climatechangegameapp.ui.others;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public final class CrispIconDrawable extends Drawable {

    private final int intrinsicSizePx;
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public CrispIconDrawable(int intrinsicSizePx) {
        this.intrinsicSizePx = intrinsicSizePx;
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(Color.WHITE);

        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        strokePaint.setColor(Color.WHITE);
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        Rect b = getBounds();
        if (b.isEmpty()) return;

        float scaleX = b.width() / 24f;
        float scaleY = b.height() / 24f;
        float scale = Math.min(scaleX, scaleY);
        float dx = b.left + (b.width() - 24f * scale) / 2f;
        float dy = b.top + (b.height() - 24f * scale) / 2f;

        canvas.save();
        canvas.translate(dx, dy);
        canvas.scale(scale, scale);
        strokePaint.setStrokeWidth(2.1f);

        Path speaker = new Path();
        speaker.moveTo(3f, 9f);
        speaker.lineTo(7f, 9f);
        speaker.lineTo(12f, 4.5f);
        speaker.lineTo(12f, 19.5f);
        speaker.lineTo(7f, 15f);
        speaker.lineTo(3f, 15f);
        speaker.close();
        canvas.drawPath(speaker, fillPaint);

        canvas.drawLine(15.5f, 9.5f, 20.5f, 14.5f, strokePaint);
        canvas.drawLine(20.5f, 9.5f, 15.5f, 14.5f, strokePaint);
        canvas.restore();
    }

    @Override
    public void setAlpha(int alpha) {
        fillPaint.setAlpha(alpha);
        strokePaint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        fillPaint.setColorFilter(colorFilter);
        strokePaint.setColorFilter(colorFilter);
    }

    @Override
    public void setTintList(@Nullable ColorStateList tint) {
        if (tint != null) {
            int color = tint.getDefaultColor();
            fillPaint.setColor(color);
            strokePaint.setColor(color);
            invalidateSelf();
        }
    }

    @Override
    public void setTint(int tintColor) {
        fillPaint.setColor(tintColor);
        strokePaint.setColor(tintColor);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    @Override
    public int getIntrinsicWidth() {
        return intrinsicSizePx;
    }

    @Override
    public int getIntrinsicHeight() {
        return intrinsicSizePx;
    }
}
