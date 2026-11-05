package com.appengers.climatechangegameapp.dialoguehandling;

import android.graphics.Bitmap;

import java.util.ArrayDeque;

/**
 * When a dialogue scene wants to play, a DialogueEvent must be instantiated and started. DialogueEvents
 * contain a list of dialogues stored inside an {@link ArrayDeque}. To use a {@code DialogueEvent}, you
 * must use the {@code initEvent()} method first to laod the dialogues into the queue and then pass it into the
 * {@code DialogueView.startEvent(DialogueEvent event) method} which will then run and render the dialogue
 *
 * @author Sadra
 */
public class DialogueEvent {

    private ArrayDeque<Dialogue> dialogueQueue = new ArrayDeque<Dialogue>();
    private Dialogue currentDialogue;
    // set to true when the dialogueEvent has ended
    private boolean ended;
    // backdrop of the current dialogue scene. Set to null to simply blur the backdrop
    private Bitmap backdrop;

    public DialogueEvent(String filename){
        ended = false;
    }

    /**
     * Where you should add all dialogues into the dialogueQueue.
     */
    public void initEvent() {}

    public void nextDialogue()
    {
        Dialogue next = dialogueQueue.pollFirst();
        if (next == null){
            ended = true;
            return;
        }
        currentDialogue = next;
    }

    public Dialogue getCurrentDialogue() {
        return currentDialogue;
    }

    public Bitmap getBackdrop() {
        return backdrop;
    }

    public boolean isEnded() {
        return ended;
    }
}

