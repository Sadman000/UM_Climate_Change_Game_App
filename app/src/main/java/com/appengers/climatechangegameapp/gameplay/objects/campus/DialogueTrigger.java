package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.Player;
import com.appengers.climatechangegameapp.dialoguehandling.DialogueEvent;
import com.appengers.climatechangegameapp.gameplay.Collidable;
import com.appengers.climatechangegameapp.gameplay.GameObject;

public class DialogueTrigger extends GameObject implements Collidable {
    private final String dialogueFile;
    private boolean triggered = false;

    public DialogueTrigger(float x, float y, float width, float height, String dialogueFile) {
        setPos(x, y);
        this.width = width;
        this.height = height;
        this.dialogueFile = dialogueFile;
        setVisible(false);
    }

    @Override
    public void init() {
        addCollider(width, height, 0, 0, true, true);
    }

    @Override
    public void onCollision(GameObject other) {
        if (triggered) {
            return;
        }
        if (other instanceof Player) {
            triggered = true;
            new DialogueEvent(dialogueFile).startEvent();
        }
    }
}