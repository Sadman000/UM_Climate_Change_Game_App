package com.appengers.climatechangegameapp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import androidx.annotation.WorkerThread;

/*
    SurfaceHolder.Callback notifies us when the surface is created, changed, or destroyed.
    Runnable allows our code to run in its own thread, while another will handle UI and other tasks
 */

/**
 * The GameView class handles drawing all components into the {@link SurfaceView} {@link Canvas} and
 * handles the basic gameloop. It also handles distributing work to the UI thread and a separate Game Thread.
 *
 * @author Sadra
 */
public class GameView extends SurfaceView implements SurfaceHolder.Callback{

    private Thread gameThread;
    // since our code will be running in its own thread, volatile allows other threads to see the
    // changes we make to this variable.
    private volatile boolean running = false;

    private boolean surfaceReady = false;
    private boolean appActive = false;
    private boolean userPaused = false;
    private final Paint paint = new Paint();

    private volatile int canvasWidth;
    private volatile int canvasHeight;

    Game game;

    public GameView(Context context, AttributeSet attributeSet){
        super(context, attributeSet);
        // register our GameView class as a callback listener via SurfaceHolder
        getHolder().addCallback(this);

    }

    // init method runs just once
    public void init(Context context, boolean loadSave)
    {
        if (game != null){
            return;
        }
        // smooths pixels when scaling the sprite (might want to set this to false if we want
        // to focus on a more pixel art aesthetic)
        paint.setFilterBitmap(true);
        game = new Game();
        game.init(context, loadSave);
    }

    // main game loop
    @WorkerThread
    private void gameLoop()
    {
        long previousTime = System.nanoTime();

        while (running)
        {
            // calculate the delta time
            long frameStart = System.nanoTime();
            float deltaTime = (frameStart - previousTime) / 1000000000f;
            previousTime = frameStart;

            deltaTime = Math.min(deltaTime, 0.05f);
            //update(deltaTime);
            game.update(deltaTime);
            drawGame();

            // set 60 fps limit
            long pastTime = (System.nanoTime() - frameStart) / 1000000;
            long sleepms = 16 - pastTime;

            if (sleepms > 0)
            {
                try{
                    Thread.sleep(sleepms);
                } catch (InterruptedException e){
                    if(!running){
                        break;
                    }
                }
            }
        }
    }

    // draw a frame
    @WorkerThread
    private void drawGame()
    {

        SurfaceHolder holder = getHolder();
        // if we cant draw yet, return
        if (!holder.getSurface().isValid()){
            return;
        }

        Canvas canvas = null;

        try{
            // we are now drawing to the canvas, nothing else can use it
            canvas = holder.lockCanvas();

            if (canvas != null)
            {
                // clear the previous frame
                canvas.drawColor(Color.BLACK);

                //playerY = (canvasHeight - playerSize) / 2f;
                game.draw(canvas, paint);
            }
        } finally {
            if (canvas != null){
                // release the canvas
                holder.unlockCanvasAndPost(canvas);
            }
        }
    }

    private void startLoop()
    {
        if (!surfaceReady || !appActive || userPaused || gameThread != null){
            return;
        }
        running = true;
        gameThread = new Thread(this::gameLoop, "GameLoop");
        gameThread.start();
    }

    private void stopLoop()
    {
        running = false;
        if (gameThread != null)
        {
            gameThread.interrupt();
            boolean interrupted = false;

            while (true)
            {
                try{
                    gameThread.join();
                    break;
                } catch (InterruptedException e){
                    interrupted = true;
                }
            }
            gameThread = null;
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // Called by Activity
    public void onAppResume()
    {
        appActive = true;
        startLoop();
    }

    public void onAppPause()
    {
        appActive = false;
        stopLoop();
    }

    public boolean isUserPaused()
    {
        return userPaused;
    }

    // when pause button is pressed
    public boolean togglePause()
    {
        userPaused = !userPaused;
        if (userPaused){
            stopLoop();
        } else{
            startLoop();
        }
        return userPaused;
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder)
    {
        surfaceReady = true;
        startLoop();
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder)
    {
        surfaceReady = false;
        stopLoop();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height){
        canvasWidth = width;
        canvasHeight = height;

        int viewportHeight = 360;
        float aspectRatio = (float) width / height;
        int viewportWidth = Math.round(viewportHeight * aspectRatio);
        SceneManager.setGameViewportSize(viewportWidth, viewportHeight);
        //game.setCameraViewport(viewportWidth, viewportHeight);
        //PersistentData.viewportWidth = width;
        //PersistentData.viewportHeight = height;
        if (userPaused && gameThread == null) {
            drawGame();
        }

    }
}
