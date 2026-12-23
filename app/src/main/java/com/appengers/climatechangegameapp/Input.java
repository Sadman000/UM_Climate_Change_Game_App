package com.appengers.climatechangegameapp;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The Input class will read user input from the UI and allow for other classes to read the user's
 * input
 *
 * @author Sadra
 */
public class Input {

    private static volatile float dirX;
    private static volatile float dirY;

    //private static volatile boolean isInteractKeyPressed;
    private static final AtomicBoolean interactPressed = new AtomicBoolean(false);

    public static void setDirX(float dirX) {
        Input.dirX = dirX;
    }

    public static void setDirY(float dirY) {
        Input.dirY = dirY;
    }

    public static void setIsInteractKeyPressed(boolean isInteractKeyPressed) {
        Input.interactPressed.set(isInteractKeyPressed);
    }
    // returns true once per press, then clears it
    public static boolean consumeInteractPress() {
        return interactPressed.getAndSet(false);
    }

    // get joystick input and convert it into x and y directions that are absolute. Either you go in
    // one direction or not
    public static int[] getJoystickInput()
    {
        // small amount of give so that the player can move in one direction without also
        // traveling in the other axis
        float threshold = 0.25f;

        int[] inp = new int[2];
        if (dirX > threshold){
            inp[0] = 1;
        } else if (dirX < -threshold){
            inp[0] = -1;
        } else{
            inp[0] = 0;
        }

        if (dirY > threshold){
            inp[1] = 1;
        } else if (dirY < -threshold){
            inp[1] = -1;
        } else{
            inp[1] = 0;
        }

        return inp;
    }

    public static float[] getJoystickInputRaw()
    {
        return new float[] {dirX, dirY};
    }
}
