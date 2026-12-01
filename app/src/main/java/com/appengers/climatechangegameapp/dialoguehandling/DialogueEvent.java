package com.appengers.climatechangegameapp.dialoguehandling;

import android.graphics.Bitmap;

import java.util.ArrayDeque;

/**
 * When a dialogue scene wants to play, a DialogueEvent must be instantiated and started. DialogueEvents
 * contain a list of dialogues stored inside an {@link ArrayDeque}. To use a {@code DialogueEvent}, you
 * simply call {@code DialogueEvent.startEvent(String dialogueFilename} where the filename is the name of the
 * JSON file storing the dialogue. The method will then call {@code DialogueManager.start(DialogueEvent event)}
 * which will then run and render the dialogue.
 *
 * @author Sadra
 */
public class DialogueEvent {

    private ArrayDeque<Dialogue> dialogueQueue = new ArrayDeque<Dialogue>();
    //private Dialogue currentDialogue;
    // set to true when the dialogueEvent has ended
    //private boolean ended;
    // backdrop of the current dialogue scene. Set to null to simply blur the backdrop
    private Bitmap backdrop;
    private String dialogueFilename;
    private Runnable dialogueEventEndTask;

    public DialogueEvent(String dialogueFilename){
        //ended = false;
        this.dialogueFilename = dialogueFilename;
    }

    public boolean startEvent() {
        // only one dialogue can run at any time.
        if (DialogueManager.isDialogueRunning()){
            return false;
        }
        // reset fields in case the dialogue event is used twice (which it shouldn't)
        dialogueQueue.clear();
        //currentDialogue = null;
        //ended = false;
        // load the dialogue
        for (Dialogue dialogue : DialogueLoader.getDialogueFromJSON(dialogueFilename)) {
            dialogueQueue.add(dialogue);
        }
        // load the backdrop
        backdrop = DialogueLoader.getBackdropFromJson(dialogueFilename);
        // render the event via DialogueView
        DialogueManager.start(this);
        return true;
    }

    /**
     *  {@code onEventEnd(Runnable task)} can have a method passed to it and the method will run when
     *  the @code DialogueEvent} instance has ended.
     * @param task The method to be called when the {@code DialogueEvent} finishes
     */
    public void onEventEnd(Runnable task)
    {
        dialogueEventEndTask = task;
    }

    public Runnable getDialogueEventEndTask() {
        return dialogueEventEndTask;
    }

    /*public Dialogue nextDialogue()
    {
        Dialogue next = dialogueQueue.pollFirst();
        if (next == null){
            ended = true;
            return next; // check if there is any reason for this line to exits or can we remove it
        }
        currentDialogue = next;
        return next;
    }*/

    /*public Dialogue getCurrentDialogue() {
        return currentDialogue;
    }*/

    public ArrayDeque<Dialogue> getDialogueQueue(){
        return dialogueQueue;
    }

    public Bitmap getBackdrop() {
        return backdrop;
    }

    /*public boolean isEnded() {
        return ended;
    }*/
}

