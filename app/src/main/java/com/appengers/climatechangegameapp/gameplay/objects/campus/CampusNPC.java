package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Direction;
import com.appengers.climatechangegameapp.SpriteManager;
import com.appengers.climatechangegameapp.dialoguehandling.DialogueEvent;
import com.appengers.climatechangegameapp.gameplay.GameObject;
import com.appengers.climatechangegameapp.gameplay.Interactable;

import java.util.Locale;

/** A stationary campus character. Supports optional dialogue via setDialogue(...). */
public class CampusNPC extends GameObject implements Interactable {
    private final String character;
    private Direction direction;
    private boolean ready;
    private String dialogueFile;
    private Runnable onDialogueEnd;

    protected CampusNPC(String character, Direction direction, float x, float y) {
        this.character = character;
        this.direction = direction;
        setPos(x, y);
        width = 32;
        height = 48;
    }

    public CampusNPC setDialogue(String dialogueFile) {
        this.dialogueFile = dialogueFile;
        return this;
    }

    public CampusNPC setDialogue(String dialogueFile, Runnable onDialogueEnd) {
        this.dialogueFile = dialogueFile;
        this.onDialogueEnd = onDialogueEnd;
        return this;
    }

    @Override
    public void init() {
        for (Direction d : Direction.values()) {
            String key = d.name().toLowerCase(Locale.ROOT);
            spriteHandler.addSprite(key, SpriteManager.getSprite("images/sprites/npc/" + character + "/" + character + "_" + key + ".png"));
        }
        ready = true;
        setDirection(direction);
        addCollider(20, 12, 6, 36, true, false);
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
        if (ready) spriteHandler.setCurrentSprite(direction.name().toLowerCase(Locale.ROOT));
    }

    public Direction getDirection() {
        return direction;
    }

    @Override
    public void onInteract() {
        if (dialogueFile == null || dialogueFile.isEmpty()) {
            return;
        }
        DialogueEvent event = new DialogueEvent(dialogueFile);
        if (onDialogueEnd != null) {
            event.onEventEnd(onDialogueEnd);
        }
        event.startEvent();
    }
}