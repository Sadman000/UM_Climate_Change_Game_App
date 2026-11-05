package com.appengers.climatechangegameapp.dialoguehandling;

/**
 * DialogueView will handle drawing the Dialogue via a dialogue box as well as the character and backdrop
 * and will handle the buttons for responses. DialogueView acts as an Android View instead of printing to
 * the canvas
 *
 * @author Sadra
 */
// should extend some layout
// Disable Interact button and Joystick while DialogueView is running.
public class DialogueView {

    private static boolean isDialogueRunning = false;
    public static void startEvent(DialogueEvent event){

    }

    public static boolean isDialogueRunning() {
        return isDialogueRunning;
    }

    public static void setIsDialogueRunning(boolean isDialogueRunning) {
        DialogueView.isDialogueRunning = isDialogueRunning;
    }
}
