package com.appengers.climatechangegameapp.gameplay;

import com.appengers.climatechangegameapp.Player;
import com.appengers.climatechangegameapp.UI;

import java.util.Collection;

/**
 * Finds the nearest {@link Interactable} to the player's feet. Runs on the game thread.
 */
public final class InteractionSystem {

    // distance in scene units from the feet to the edge of the object
    private static final float RANGE = 24f;

    private InteractionSystem() {}

    public static void update(Collection<GameObject> objects, boolean pressed) {
        Interactable target = findNearest(objects);
        UI.setInteractAvailable(target != null);

        // called after the loop, so onInteract() may safely add or remove objects
        if (pressed && target != null) {
            target.onInteract();
        }
    }

    private static Interactable findNearest(Collection<GameObject> objects) {
        Player player = null;
        for (GameObject object : objects) {
            if (object instanceof Player) {
                player = (Player) object;
                break;
            }
        }
        if (player == null) {
            return null;
        }

        float feetX = player.getX() + player.getWidth() / 2f;
        float feetY = player.getY() + player.getHeight();
        ColliderGroup group = player.getColliderGroup();
        if (group != null && !group.getColliders().isEmpty()) {
            Collider feet = group.getColliders().get(0);
            feetX = feet.getX() + feet.getWidth() / 2f;
            feetY = feet.getY() + feet.getHeight() / 2f;
        }

        Interactable nearest = null;
        float best = RANGE * RANGE;
        for (GameObject object : objects) {
            if (!(object instanceof Interactable) || !object.isVisible()) {
                continue;
            }
            // closest point on the object's bounds to the feet
            float closestX = Math.max(object.getX(), Math.min(feetX, object.getX() + object.getWidth()));
            float closestY = Math.max(object.getY(), Math.min(feetY, object.getY() + object.getHeight()));
            float dx = feetX - closestX;
            float dy = feetY - closestY;
            float distance = dx * dx + dy * dy;
            if (distance <= best) {
                best = distance;
                nearest = (Interactable) object;
            }
        }
        return nearest;
    }
}
