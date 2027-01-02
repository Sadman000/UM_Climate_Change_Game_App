package com.appengers.climatechangegameapp.gameplay.objects.campus;

import android.util.Log;

import com.appengers.climatechangegameapp.Direction;
import com.appengers.climatechangegameapp.Player;
import com.appengers.climatechangegameapp.SpriteManager;
import com.appengers.climatechangegameapp.dialoguehandling.DialogueEvent;
import com.appengers.climatechangegameapp.dialoguehandling.DialogueManager;
import com.appengers.climatechangegameapp.gameplay.GameObject;
import com.appengers.climatechangegameapp.gameplay.Interactable;

import java.util.Locale;

public class NPC extends GameObject implements Interactable {

    private static final String TAG = "NPC";
    private static final String SPRITE_FOLDER = "images/sprites/npc/";
    private static final float TURN_MARGIN = 4f;

    private final String spriteName;
    private final String dialogueFile;

    private Direction direction;
    private boolean facePlayer = false;
    private Player player;

    public NPC(String spriteName, Direction direction, float x, float y) {
        this(spriteName, direction, x, y, null);
    }

    public NPC(String spriteName, Direction direction, float x, float y, String dialogueFile) {
        this.spriteName = spriteName;
        this.direction = direction == null ? Direction.DOWN : direction;
        this.dialogueFile = dialogueFile;
        width = 32;
        height = 48;
        setPos(x, y);
    }

    @Override
    public void init() {
        for (Direction dir : Direction.values()) {
            loadSprite(dir);
        }
        showSprite();
        addCollider(24, 12, 4, 36, true, false);
    }

    @Override
    public void update(float deltaTime) {
        if (facePlayer && player != null) {
            turnTo(directionToPlayer());
        }
    }

    @Override
    public void onInteract() {
        if (dialogueFile == null || dialogueFile.isEmpty() || DialogueManager.isDialogueRunning()) {
            return;
        }
        try {
            new DialogueEvent(dialogueFile).startEvent();
        } catch (RuntimeException e) {
            Log.e(TAG, "Could not start dialogue " + dialogueFile, e);
        }
    }

    public void setDirection(Direction direction) {
        facePlayer = false;
        turnTo(direction);
    }

    public void setFacePlayer(boolean facePlayer, Player player) {
        this.facePlayer = facePlayer;
        this.player = player;
    }

    public Direction getDirection() {
        return direction;
    }

    private void loadSprite(Direction dir) {
        String path = SPRITE_FOLDER + spriteName + "/" + spriteName + "_"
                + dir.name().toLowerCase(Locale.ROOT) + ".png";
        try {
            spriteHandler.addSprite(dir.name(), SpriteManager.getSprite(path));
        } catch (IllegalStateException e) {
            Log.w(TAG, "Missing sprite " + path);
        }
    }

    private void showSprite() {
        if (spriteHandler.get(direction.name()) != null) {
            spriteHandler.setCurrentSprite(direction.name());
        }
    }

    private void turnTo(Direction newDirection) {
        if (newDirection == null || newDirection == direction) {
            return;
        }
        direction = newDirection;
        showSprite();
    }

    private Direction directionToPlayer() {
        float dx = (player.getX() + player.getWidth() / 2f) - (x + width / 2f);
        float dy = (player.getY() + player.getHeight()) - (y + height);

        boolean sideways = direction == Direction.LEFT || direction == Direction.RIGHT;
        float margin = sideways ? TURN_MARGIN : -TURN_MARGIN;

        if (Math.abs(dx) + margin > Math.abs(dy)) {
            return dx < 0 ? Direction.LEFT : Direction.RIGHT;
        }
        return dy < 0 ? Direction.UP : Direction.DOWN;
    }
}
