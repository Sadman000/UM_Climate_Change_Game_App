package com.appengers.climatechangegameapp.dialoguehandling;

import android.graphics.Bitmap;

/**
 * The Dialogue class handles character's dialogue in the game. This includes the spoken text,
 * the character speaking, their action and possible responses.
 * @author Sadra
 */
public class Dialogue {
    private String text;
    private Response[] responses;
    private Bitmap characterSprite;
    private Characters character;
    private CharacterActions action;

    public Dialogue(Characters character, String text, CharacterActions action, Response[] responses){
        this.character = character;
        this.text = text;
        this.action = action;
        this.responses = responses;

        // TODO: Select correct character sprite based ono action. Maybe Use a HashMap to map sprites to actions
    }

    public String getText() {
        return text;
    }

    public Response[] getResponses() {
        return responses;
    }
}
