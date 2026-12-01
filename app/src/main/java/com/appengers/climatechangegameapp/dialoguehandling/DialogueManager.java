package com.appengers.climatechangegameapp.dialoguehandling;

import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The {@code DialogueManager} handles starting and ending dialogues as well as if a dialogue is currently
 * running.
 *
 * @author Sadra
 */
public final class DialogueManager {

    private static volatile WeakReference<DialogueView> viewRef = new WeakReference<>(null);

    private static final AtomicBoolean running = new AtomicBoolean(false);

    // method to run when finishing a dialogueEvent. Maybe not the greatest way to do it, but it should
    // be fine since you cant start more than one dialogue event at once, so another event should not
    // be able to override this. A better method may be to make a dialogue queue, but this should work
    // for now
    private static Runnable onFinishTask;


    private DialogueManager() {}

    public static void attach(DialogueView view) {
        viewRef = new WeakReference<>(view);
    }

    public static void detach(DialogueView view) {
        if (viewRef.get() == view) {
            viewRef = new WeakReference<>(null);
            running.set(false);
        }
    }

    public static boolean start(DialogueEvent event) {
        DialogueView view = viewRef.get();

        if (view == null || !running.compareAndSet(false, true)) {
            return false;
        }

        onFinishTask = event.getDialogueEventEndTask();

        view.post(() -> {
            if (viewRef.get() != view) {
                running.set(false);
                return;
            }

            try {
                view.startEvent(event);
            } catch (RuntimeException e) {
                running.set(false);
                throw e;
            }
        });

        return true;
    }

    public static void finish() {
        running.set(false);
        if (onFinishTask != null){
            onFinishTask.run();
            onFinishTask = null;
        }
    }

    public static boolean isDialogueRunning() {
        return running.get();
    }
}
