package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.gameplay.GameObject;
import java.util.ArrayList;
import java.util.List;

/** Invisible static collider group. Coordinates are relative to the scene origin. */
public class SceneBarriers extends GameObject {
    private final List<float[]> boxes = new ArrayList<>();

    public SceneBarriers() {
        setPos(0, 0);
        setVisible(false);
    }

    public SceneBarriers box(float x, float y, float width, float height) {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Invalid barrier size");
        boxes.add(new float[]{x, y, width, height});
        return this;
    }

    @Override
    public void init() {
        for (float[] b : boxes) addCollider(b[2], b[3], b[0], b[1], true, false);
    }
}
