package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Input;
import com.appengers.climatechangegameapp.Player;
import java.util.Locale;

/** Uses the existing player and its controls, with a reference-facing idle pose at spawn. */
public class CampusPlayer extends Player {
    private final String initialIdle;
    private boolean hasMoved;

    public CampusPlayer(float x, float y, com.appengers.climatechangegameapp.Direction facing) {
        super(x, y);
        initialIdle = "idle_" + facing.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public void init() {
        super.init();
        getColliderGroup().setDrawOutline(false);
        animationHandler.playClip(initialIdle, true);
    }

    @Override
    public void update(float deltaTime) {
        // Keep the intended pose until the first movement. After that, use Player's normal logic.
        if (!hasMoved) {
            int[] input = Input.getJoystickInput();
            hasMoved = input[0] != 0 || input[1] != 0;
            if (!hasMoved) return;
        }
        super.update(deltaTime);
    }
}
