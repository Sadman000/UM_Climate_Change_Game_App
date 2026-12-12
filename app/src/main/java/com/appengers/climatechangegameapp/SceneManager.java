package com.appengers.climatechangegameapp;

import com.appengers.climatechangegameapp.scenes.TestScene;

import java.util.HashMap;
import java.util.concurrent.atomic.AtomicReference;

/**
 * The SceneManager will store all {@link Scene}s in the game and will handle transitioning between them
 *
 * @author Sadra
 */
public class SceneManager {

    private enum State {
        IDLE,
        FADE_IN,
        LOAD,
        FADE_OUT
    };

    private static class TransitionRequest{
        String name;
        float fadeTime;

        TransitionRequest(String name, float fadeTime) {
            this.name = name;
            this.fadeTime = fadeTime;
        }
    }
    private static AtomicReference<TransitionRequest> pending = new AtomicReference<>();
    // all scenes must have a unique name to be referenced by
    public static HashMap<String,Scene> scenes = new HashMap<>();
    public static Scene currentScene;
    private static String currentSceneName;
    private static State state = State.IDLE;
    private static String nextSceneName;
    private static float elapsed = 0;
    private static float fadeDuration = 0;

    // scenes go here
    public static void init()
    {
        scenes.put("TestScene", new TestScene());
    }
    public static void setInitialScene(String name){
        currentScene = scenes.get(name);
        currentSceneName = name;
        currentScene.init();
    }

    public static Scene getCurrentScene(){
        return currentScene;
    }

    public static String getCurrentSceneName(){
        return currentSceneName;
    }

    public static boolean hasScene(String name){
        return name != null && scenes.containsKey(name);
    }

    public static void switchScenes(String name, int fadeTime)
    {

        if (fadeTime < 0){ // prevent negative fadeTime values
            return;
        }
        pending.set(new TransitionRequest(name, fadeTime));
    }

    // handles loading and fading between two scenes
    public static void update(float deltaTime)
    {
        if (state == State.IDLE){
            TransitionRequest request = pending.getAndSet(null);

            if (request == null){
                currentScene.update(deltaTime);
                return;
            }

            nextSceneName = request.name;
            fadeDuration = request.fadeTime;
            elapsed = 0;
            state = State.FADE_OUT;
        }

        // handle logic for different states
        switch(state)
        {
            case FADE_OUT:
                elapsed += deltaTime;

                // only load the next scene when the screen has completely faded to black
                // this is to prevent jarring cuts
                if (elapsed >= fadeDuration){
                    state = State.LOAD;
                }
                break;

            case LOAD:
                // clear all current colliders in collision manager
                CollisionManager.clearColliders();
                AnimationManager.clearAnimations();
                currentScene = scenes.get(nextSceneName);
                currentSceneName = nextSceneName;
                currentScene.init();
                elapsed = 0;
                state = State.FADE_IN;
                break;

            case FADE_IN:
                elapsed += deltaTime;
                if (elapsed >= fadeDuration){
                    elapsed = 0;
                    state = State.IDLE;
                }
                break;

            case IDLE:
                break;
        }

    }

    // return the opacity of the black overlay
    public static int getFadeAlpha()
    {
        // progress ranges from 0 - 1
        float progress = 0;

        switch (state)
        {
            case FADE_OUT:
                // check for fadeDuration == 0 to prevent division by zero
                progress = fadeDuration == 0 ? 1 :  Math.min(elapsed / fadeDuration, 1);
                return Math.round(progress * 255);

            case LOAD:
                return 255;

            case FADE_IN:
                progress = fadeDuration == 0 ? 1 : Math.min(elapsed / fadeDuration, 1);
                return Math.round((1-progress) * 255);

            default:
                return 0;
        }
    }
}
