package com.appengers.climatechangegameapp;

import com.appengers.climatechangegameapp.scenes.TestScene;
import com.appengers.climatechangegameapp.scenes.TestScene2;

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

    // defaults for 16/9 aspect ratio
    private static int gameViewportWidth = 640;
    private static int gameViewportHeight = 360;

    public static void init()
    {
        scenes = SceneRegistry.createScenes();
    }
    public static void setInitialScene(String name){
        if (!scenes.containsKey(name)){
            throw new IllegalArgumentException("Scene: " + name + " is not found!");
        }
        currentScene = scenes.get(name);
        currentSceneName = name;
        currentScene.enter();
        //UI.showSceneBanner(currentScene.getSceneName(), 2000, 300);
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

        if (fadeTime < 0 || !scenes.containsKey(name)){ // prevent negative fadeTime values and invalid scenes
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
                // exit the current scene and enter the new one
                currentScene.exit();
                currentScene = scenes.get(nextSceneName);
                currentSceneName = nextSceneName;
                currentScene.enter();

                elapsed = 0;
                state = State.FADE_IN;
                break;

            case FADE_IN:
                elapsed += deltaTime;
                if (elapsed >= fadeDuration){
                    elapsed = 0;
                    state = State.IDLE;
                    // show the banner once the scene has been fully loaded
                    UI.showSceneBanner(currentScene.getSceneName(), 2000, 300);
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

    public static void setGameViewportSize(int width, int height){
        if (width <= 0 || height <= 0){
            throw new IllegalArgumentException("Width and Height cannot be less than or equal to zero!");
        }

        gameViewportWidth = width;
        gameViewportHeight = height;
    }

    public static int getGameViewportWidth() {
        return gameViewportWidth;
    }

    public static int getGameViewportHeight() {
        return gameViewportHeight;
    }
}
