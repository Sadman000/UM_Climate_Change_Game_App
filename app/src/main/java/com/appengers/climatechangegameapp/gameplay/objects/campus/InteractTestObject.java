package com.appengers.climatechangegameapp.gameplay.objects.campus;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.Log;

import com.appengers.climatechangegameapp.dialoguehandling.DialogueEvent;
import com.appengers.climatechangegameapp.gameplay.GameObject;
import com.appengers.climatechangegameapp.gameplay.Interactable;

// TODO: remove before merge
public class InteractTestObject extends GameObject implements Interactable {

    private boolean toggled;

    public InteractTestObject(float x, float y) {
        setPos(x, y);
        width = 24;
        height = 24;
    }

    // draws a plain square, so no sprite is needed
    @Override
    public void draw(Canvas canvas, Paint paint) {
        int oldColor = paint.getColor();
        paint.setColor(toggled ? Color.GREEN : Color.MAGENTA);
        canvas.drawRect(x, y, x + width, y + height, paint);
        paint.setColor(oldColor);
    }

    @Override
    public void onInteract() {
        toggled = !toggled;
        Log.d("InteractTest", "onInteract, toggled=" + toggled);
        new DialogueEvent("JohnDialogueEventDemo.json").startEvent();
    }
}
