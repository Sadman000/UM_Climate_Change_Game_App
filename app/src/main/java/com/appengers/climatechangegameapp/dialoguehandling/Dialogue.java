package com.appengers.climatechangegameapp.dialoguehandling;

import android.graphics.Bitmap;

import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.SpriteManager;

import java.util.Locale;

/**
 * The {@code Dialogue} class handles character's dialogue in the game. This includes the spoken text,
 * the character speaking, their action and possible responses. A conversation can have many dialogues.
 *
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

        //characterSprite = SpriteManager.get(R.drawable.school_boy);
        characterSprite = SpriteManager.get(
                String.format("images/characters/%s/actions/%s_%s.png",
                        character.name().toLowerCase(Locale.ROOT),
                        character.name().toLowerCase(Locale.ROOT),
                        action.name()
                ));

    }

    public String getText() {
        return text;
    }

    public Response[] getResponses() {
        return responses;
    }

    public Bitmap getCharacterSprite() {
        return characterSprite;
    }

    public String getCharacterName(){
        return character.name;
    }
}
