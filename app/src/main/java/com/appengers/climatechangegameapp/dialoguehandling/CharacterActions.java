package com.appengers.climatechangegameapp.dialoguehandling;

/**
 * {@code CharacterActions} contains all possible actions/emotions of characters during a dialogue. The current
 * sprite for any given character is chosen based on their current action. Used by the {@link Dialogue} class
 *
 * @author Sadra
 */
public enum CharacterActions {
    NEUTRAL("neutral"),
    HAPPY("happy"),
    SAD("sad"),
    WORRIED("worried"),
    SHOCKED("shocked"),
    ANGRY("angry"),
    ANNOYED("annoyed"),
    GUILTY("guilty"),
    SMUG("smug"),
    HURT("hurt"),
    EMBARRASED("embarrased");

    public final String action;
    private CharacterActions(String action) {
        this.action = action;
    }
}
