package com.appengers.climatechangegameapp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import com.appengers.climatechangegameapp.weather.WeatherSystem;
import com.appengers.climatechangegameapp.dialoguehandling.DialogueLoader;
import com.appengers.climatechangegameapp.gameplay.GameObject;

/**
 * The Game class handles the initialization of game components, updating {@link Scene}s in the game and
 * drawing the camera viewport onto the {@link Canvas} via the {@link GameView} class
 *
 * @author Sadra
 */
public class Game {

    //Camera camera = new Camera(210*3,90*3);
    //Camera camera = new Camera(PersistentData.viewportWidth/4, PersistentData.viewportHeight/4);
    private final WeatherSystem weatherSystem = new WeatherSystem();


    public Game(){

    }

    public void init(Context context, boolean loadSave)
    {
        SpriteManager.init(context);
        DialogueLoader.init(context);
        SceneManager.init();

        SaveManager.SaveData save = loadSave ? SaveManager.load(context) : null;
        if (save != null && SceneManager.hasScene(save.scene)) {
            SceneManager.setInitialScene(save.scene);
            GameObject player = SceneManager.getCurrentScene().findGameObjectById("Player");
            if (player != null) {
                player.setPos(save.playerX, save.playerY);
            }
        } else {
            SceneManager.setInitialScene("CampusRoadWetFloodedScene");
        }
    }


    public void update(float deltaTime){
        SceneManager.update(deltaTime);
        Scene currentScene = SceneManager.getCurrentScene();
        Camera camera = currentScene.getCamera();
        camera.update();
        /*camera.follow(PersistentData.playerX, PersistentData.playerY, currentScene.getSceneWidth(),
                currentScene.getSceneHeight());*/

        weatherSystem.setWeather(currentScene.getWeather());
        weatherSystem.update(deltaTime, camera.getViewportWidth(), camera.getViewportHeight());
    }

    public void draw(Canvas canvas, Paint paint){

        Camera camera = SceneManager.getCurrentScene().getCamera();

        float viewportWidth = camera.getViewportWidth();
        float viewportHeight = camera.getViewportHeight();

        float scaleX = canvas.getWidth() / viewportWidth;
        float scaleY = canvas.getHeight() / viewportHeight;

        float scale = Math.min(scaleX, scaleY);

        // redundant code, only needed if aspect ratio of phone and viewport dont align
        float offsetX = (canvas.getWidth() - viewportWidth * scale) / 2f;
        float offsetY = (canvas.getHeight() - viewportHeight * scale) / 2f;

        canvas.save();

        canvas.translate(offsetX, offsetY);
        canvas.scale(scale, scale);

        canvas.clipRect(0, 0, viewportWidth, viewportHeight);

        canvas.save();
        canvas.translate(-camera.getX(), -camera.getY());
        SceneManager.getCurrentScene().draw(canvas, paint);
        canvas.restore();

        weatherSystem.draw(canvas);

        canvas.restore();

        int alpha = SceneManager.getFadeAlpha();
        if (alpha > 0){
            canvas.drawColor(Color.argb(alpha, 0, 0, 0));
        }
    }


    /*public void setCameraViewport(int width, int height)
    {

        SceneManager.getCurrentScene().getCamera().setViewportSize(width, height);
    }*/
}
