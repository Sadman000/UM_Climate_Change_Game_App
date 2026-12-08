package com.appengers.climatechangegameapp;

import com.appengers.climatechangegameapp.gameplay.GameObject;

public class Player extends GameObject {

    public Player(float x, float y){
        setPos(x, y);
    }
    @Override
    public void init() {
        sprite = SpriteManager.get(R.drawable.player);
        width = 32;
        height = 64;
        setCollider();
        collider.setDrawOutline(true);
    }

    @Override
    public void update(float deltaTime) {

        int[] dir = Input.getJoystickInput();
        setPos(x+dir[0]*80 * deltaTime, y+dir[1]*80 * deltaTime);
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
