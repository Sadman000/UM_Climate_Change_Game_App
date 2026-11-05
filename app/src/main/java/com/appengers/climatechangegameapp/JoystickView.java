
package com.appengers.climatechangegameapp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class JoystickView extends View {

    public interface OnMoveListener {
        void onMove(float x, float y);
    }

    private OnMoveListener listener;

    private final Paint basePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint knobPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float knobX = 0;
    private float knobY = 0;

    private int activePointerId = -1;

    public JoystickView(Context context, AttributeSet attrs) {
        super(context, attrs);

        basePaint.setColor(Color.argb(90, 40, 40, 40));
        knobPaint.setColor(Color.argb(190, 40, 40, 40));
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

        // Draw the fixed outer circle.
        canvas.drawCircle(
                centerX, centerY, radius, basePaint
        );

        // Draw the movable inner circle.
        canvas.drawCircle(
                centerX + knobX,
                centerY + knobY,
                radius * 0.4f,
                knobPaint
        );
    }

    private void moveKnob(float touchX, float touchY) {
        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        float radius = Math.min(getWidth(), getHeight()) * 0.35f;

        if (radius <= 0) {
            return;
        }

        float dx = touchX - centerX;
        float dy = touchY - centerY;

        float distance = (float) Math.hypot(dx, dy);

        // Restrict the knob to the outer circle.
        if (distance > radius) {
            dx = dx / distance * radius;
            dy = dy / distance * radius;
        }

        knobX = dx;
        knobY = dy;

        // Convert movement into values from -1 to 1.
        if (listener != null) {
            listener.onMove(knobX / radius, knobY / radius);
        }

        invalidate();
    }

    public void reset() {
        activePointerId = -1;
        knobX = 0;
        knobY = 0;

        if (listener != null) {
            listener.onMove(0, 0);
        }

        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {

            case MotionEvent.ACTION_DOWN:
                activePointerId = event.getPointerId(0);
                moveKnob(event.getX(0), event.getY(0));
                return true;

            case MotionEvent.ACTION_MOVE:
                int index = event.findPointerIndex(activePointerId);

                if (index >= 0) {
                    moveKnob(event.getX(index), event.getY(index));
                }
                return true;

            case MotionEvent.ACTION_POINTER_UP:
                if (event.getPointerId(event.getActionIndex())
                        == activePointerId) {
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
