package com.appengers.climatechangegameapp.weather;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import java.util.Random;

/**
 * Draws weather effects (rain, storms with lightning) over the camera viewport.
 * Weather fades in and out smoothly when the scene's {@link WeatherType} changes.
 *
 * @author Mujahid
 */
public class WeatherSystem {

    private static final int MAX_DROPS = 260;
    private static final float FADE_SPEED = 0.5f;

    private final float[] dropX = new float[MAX_DROPS];
    private final float[] dropY = new float[MAX_DROPS];
    private final float[] dropSpeed = new float[MAX_DROPS];
    private final float[] dropLength = new float[MAX_DROPS];

    private final Random random = new Random();
    private final Paint rainPaint = new Paint();
    private final Paint overlayPaint = new Paint();

    private WeatherType type = WeatherType.CLEAR;
    private WeatherType look = WeatherType.RAIN;
    private float intensity = 0f;
    private float width = 0f;
    private float height = 0f;

    private float lightningTimer = 0f;
    private float lightningFlash = 0f;

    public WeatherSystem() {
        rainPaint.setAntiAlias(true);
        rainPaint.setStrokeWidth(0.8f);
        rainPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setWeather(WeatherType newType) {
        if (newType == null) {
            newType = WeatherType.CLEAR;
        }
        if (newType == WeatherType.STORM && type != WeatherType.STORM) {
            lightningTimer = nextLightningDelay();
        }
        type = newType;
        if (newType != WeatherType.CLEAR) {
            look = newType;
        }
    }

    public WeatherType getWeather() {
        return type;
    }

    public void update(float deltaTime, float viewportWidth, float viewportHeight) {
        if (viewportWidth != width || viewportHeight != height) {
            width = viewportWidth;
            height = viewportHeight;
            for (int i = 0; i < MAX_DROPS; i++) {
                respawn(i, random.nextFloat() * height);
            }
        }

        float target = type == WeatherType.CLEAR ? 0f : 1f;
        if (intensity < target) {
            intensity = Math.min(target, intensity + FADE_SPEED * deltaTime);
        } else if (intensity > target) {
            intensity = Math.max(target, intensity - FADE_SPEED * deltaTime);
        }

        if (intensity <= 0f) {
            lightningFlash = 0f;
            return;
        }

        float wind = windSpeed();
        int count = activeDrops();
        for (int i = 0; i < count; i++) {
            dropY[i] += dropSpeed[i] * deltaTime;
            dropX[i] += wind * deltaTime;
            if (dropY[i] > height || dropX[i] > width + 20) {
                respawn(i, -dropLength[i]);
            }
        }

        lightningFlash = Math.max(0f, lightningFlash - deltaTime * 3f);
        if (type == WeatherType.STORM) {
            lightningTimer -= deltaTime;
            if (lightningTimer <= 0f) {
                lightningFlash = 1f;
                lightningTimer = nextLightningDelay();
            }
        }
    }

    public void draw(Canvas canvas) {
        if (intensity <= 0f) {
            return;
        }

        int darkness = (int) (intensity * (look == WeatherType.STORM ? 90 : 55));
        overlayPaint.setColor(Color.argb(darkness, 20, 30, 50));
        canvas.drawRect(0, 0, width, height, overlayPaint);

        rainPaint.setColor(Color.argb((int) (intensity * 170), 190, 210, 235));
        float wind = windSpeed();
        int count = activeDrops();
        for (int i = 0; i < count; i++) {
            float slant = wind / dropSpeed[i] * dropLength[i];
            canvas.drawLine(dropX[i], dropY[i], dropX[i] + slant, dropY[i] + dropLength[i], rainPaint);
        }

        if (lightningFlash > 0f) {
            overlayPaint.setColor(Color.argb((int) (lightningFlash * 170), 255, 255, 255));
            canvas.drawRect(0, 0, width, height, overlayPaint);
        }
    }

    private void respawn(int i, float y) {
        float wind = Math.abs(windSpeed());
        dropX[i] = random.nextFloat() * (width + wind) - wind;
        dropY[i] = y;
        dropSpeed[i] = 260f + random.nextFloat() * 120f;
        dropLength[i] = 7f + random.nextFloat() * 7f;
    }

    private int activeDrops() {
        int max = look == WeatherType.STORM ? MAX_DROPS : 140;
        return Math.round(max * intensity);
    }

    private float windSpeed() {
        return look == WeatherType.STORM ? 130f : 50f;
    }

    private float nextLightningDelay() {
        return 4f + random.nextFloat() * 6f;
    }
}
