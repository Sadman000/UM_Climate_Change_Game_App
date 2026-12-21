package com.appengers.climatechangegameapp;

import com.appengers.climatechangegameapp.gameplay.GameObject;

import java.util.ArrayList;

/**
 * The {@code AnimationManager} stores all {@link GameObject} {@link AnimationHandler}s and will
 * handle calling the update method for each {@link AnimationHandler}
 *
 * @author Sadra
 */
public class AnimationManager {

    private static ArrayList<AnimationHandler> animationHandlers = new ArrayList<>();

    public static void update(float deltatime){
        for (AnimationHandler animationHandler : animationHandlers){
            animationHandler.update(deltatime);
        }
    }

    public static boolean addAnimationHandler(AnimationHandler animationHandler){
        if (!animationHandlers.contains(animationHandler)){
            animationHandlers.add(animationHandler);
            return true;
        } else {
            return false;
        }
    }

    public static boolean removeAnimationHandler(AnimationHandler animationHandler){
        if (animationHandlers.contains(animationHandler)){
            animationHandlers.remove(animationHandler);
            return true;
        } else {
            return false;
        }
    }

    public static void clearAnimations() {
        animationHandlers.clear();
    }
}

