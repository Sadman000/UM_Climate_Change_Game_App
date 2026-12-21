package com.appengers.climatechangegameapp;

import com.appengers.climatechangegameapp.gameplay.GameObject;

import java.util.Locale;

public class Player extends GameObject {

    public enum Direction{
        UP,
        DOWN,
        LEFT,
        RIGHT
    }
    private Direction directionEnum = Direction.RIGHT;
    public Player(float x, float y){
        setPos(x, y);
    }
    @Override
    public void init() {

        //sprite = SpriteManager.get(R.drawable.player);
        spriteHandler.addSprite("Sprite 1", new Sprite(SpriteManager.get(R.drawable.player)));
        setAnimationHandler();


        animationHandler.addAnimationClip("walk_right", new AnimationClip("animations/test/walk_right", 8));
        animationHandler.addAnimationClip("walk_left", new AnimationClip("animations/test/walk_left", 8));
        animationHandler.addAnimationClip("walk_up", new AnimationClip("animations/test/walk_up", 8));
        animationHandler.addAnimationClip("walk_down", new AnimationClip("animations/test/walk_down", 8));
        animationHandler.addAnimationClip("idle_up", new AnimationClip("animations/test/idle_up", 8));
        animationHandler.addAnimationClip("idle_down", new AnimationClip("animations/test/idle_down", 8));
        animationHandler.addAnimationClip("idle_left", new AnimationClip("animations/test/idle_left", 8));
        animationHandler.addAnimationClip("idle_right", new AnimationClip("animations/test/idle_right", 8));

        animationHandler.playClip("idle_down", true);
        width = 32;
        height = 48;
        // add collider just for players feet
        addCollider(width * 0.625f, height * 0.25f, width * 0.1875f, height * 0.75f, false, false);
        colliderGroup.setDrawOutline(true);
    }

    @Override
    public void update(float deltaTime) {
        
        int[] dir = Input.getJoystickInput();
        setPos(x+dir[0]*80 * deltaTime, y+dir[1]*80 * deltaTime);

        if (dir[0] > 0){
            animationHandler.playClip("walk_right", true);
            directionEnum = Direction.RIGHT;
        } else if (dir[0] < 0){
            animationHandler.playClip("walk_left", true);
            directionEnum = Direction.LEFT;
        } else if (dir[1] > 0){
            animationHandler.playClip("walk_down", true);
            directionEnum = Direction.DOWN;
        } else if (dir[1] < 0){
            animationHandler.playClip("walk_up", true);
            directionEnum = Direction.UP;
        } else {
            // play idle animation
            animationHandler.playClip("idle_" + directionEnum.toString().toLowerCase(Locale.ROOT), true);
        }
    }

    @Override
    public void setX(float x) {
        super.setX(x);
        PersistentData.playerX = x;
    }

    @Override
    public void setY(float y) {
        super.setY(y);
        PersistentData.playerY = y;
    }

    @Override
    public void setPos(float x, float y){
        this.x = x;
        this.y = y;
        PersistentData.playerX = x;
        PersistentData.playerY = y;
    }
}
