
package com.appengers.climatechangegameapp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

public class JoystickView extends View {

    public interface OnMoveListener {
        void onMove(float x, float y);
    }

    private OnMoveListener listener;

    private final Paint baseFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint baseBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint knobFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint knobBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint knobHighlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float knobX = 0;
    private float knobY = 0;

    // Tracks where the user first touched so off-center taps don't jerk the player
    private float touchOriginX = 0;
    private float touchOriginY = 0;
    private boolean isDragging = false;

    private int activePointerId = -1;

    public JoystickView(Context context, AttributeSet attrs) {
        super(context, attrs);

        baseFillPaint.setStyle(Paint.Style.FILL);
        baseFillPaint.setColor(Color.argb(115, 62, 42, 24));

        baseBorderPaint.setStyle(Paint.Style.STROKE);
        baseBorderPaint.setStrokeWidth(5f);
        baseBorderPaint.setColor(Color.argb(200, 42, 24, 12));

        tickPaint.setStyle(Paint.Style.FILL);
        tickPaint.setColor(Color.argb(160, 245, 215, 140));

        knobFillPaint.setStyle(Paint.Style.FILL);
        knobFillPaint.setColor(Color.argb(235, 224, 165, 58));

        knobBorderPaint.setStyle(Paint.Style.STROKE);
        knobBorderPaint.setStrokeWidth(5f);
        knobBorderPaint.setColor(Color.argb(235, 58, 34, 14));

        knobHighlightPaint.setStyle(Paint.Style.STROKE);
        knobHighlightPaint.setStrokeWidth(3f);
        knobHighlightPaint.setColor(Color.argb(170, 255, 232, 150));
    }

    public void setOnMoveListener(OnMoveListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        float radius = Math.min(getWidth(), getHeight()) * 0.35f;

        // 1. Draw outer base circle + border (slightly brighter when active)
        baseFillPaint.setAlpha(isDragging ? 145 : 115);
        canvas.drawCircle(centerX, centerY, radius, baseFillPaint);
        canvas.drawCircle(centerX, centerY, radius, baseBorderPaint);

        // 2. Draw 4 directional dots inside the outer ring
        float tickOffset = radius * 0.72f;
        float tickRadius = radius * 0.07f;
        canvas.drawCircle(centerX, centerY - tickOffset, tickRadius, tickPaint);
        canvas.drawCircle(centerX, centerY + tickOffset, tickRadius, tickPaint);
        canvas.drawCircle(centerX - tickOffset, centerY, tickRadius, tickPaint);
        canvas.drawCircle(centerX + tickOffset, centerY, tickRadius, tickPaint);

        // 3. Draw movable gold thumbstick knob (scales up slightly when held)
        float knobRadius = radius * (isDragging ? 0.45f : 0.42f);
        float kx = centerX + knobX;
        float ky = centerY + knobY;

        canvas.drawCircle(kx, ky, knobRadius, knobFillPaint);
        canvas.drawCircle(kx, ky, knobRadius - 4f, knobHighlightPaint);
        canvas.drawCircle(kx, ky, knobRadius, knobBorderPaint);

        // 4. Smoothly glide knob back to center after release
        if (!isDragging && (Math.abs(knobX) > 0.5f || Math.abs(knobY) > 0.5f)) {
            knobX *= 0.65f;
            knobY *= 0.65f;
            postInvalidateOnAnimation();
        } else if (!isDragging) {
            knobX = 0;
            knobY = 0;
        }
    }

    private void moveKnob(float touchX, float touchY) {
        float radius = Math.min(getWidth(), getHeight()) * 0.35f;
        if (radius <= 0) {
            return;
        }

        float dx = touchX - touchOriginX;
        float dy = touchY - touchOriginY;
        float distance = (float) Math.hypot(dx, dy);

        // Restrict the knob to the outer circle
        if (distance > radius) {
            dx = dx / distance * radius;
            dy = dy / distance * radius;
        }

        knobX = dx;
        knobY = dy;

        if (listener != null) {
            listener.onMove(knobX / radius, knobY / radius);
        }

        invalidate();
    }

    public void reset() {
        activePointerId = -1;
        isDragging = false;

        if (listener != null) {
            listener.onMove(0, 0);
        }

        postInvalidateOnAnimation();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {

            case MotionEvent.ACTION_DOWN:
                activePointerId = event.getPointerId(0);
                touchOriginX = event.getX(0);
                touchOriginY = event.getY(0);
                isDragging = true;
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                moveKnob(touchOriginX, touchOriginY);
                return true;

            case MotionEvent.ACTION_MOVE:
                int index = event.findPointerIndex(activePointerId);
                if (index >= 0) {
                    moveKnob(event.getX(index), event.getY(index));
                }
                return true;

            case MotionEvent.ACTION_POINTER_UP:
                if (event.getPointerId(event.getActionIndex()) == activePointerId) {
                    reset();
                }
                return true;

            case MotionEvent.ACTION_UP:
                performClick();
                reset();
                return true;

            case MotionEvent.ACTION_CANCEL:
                reset();
                return true;
        }

        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }
}
