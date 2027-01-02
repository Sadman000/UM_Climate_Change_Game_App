package com.appengers.climatechangegameapp.gameplay.objects.campus;

import com.appengers.climatechangegameapp.SceneManager;
import com.appengers.climatechangegameapp.gameplay.Collidable;
import com.appengers.climatechangegameapp.gameplay.GameObject;

public class portal extends GameObject implements Collidable {

    String level;
    public portal(String level, float x, float y){
        this.level = level;
        setPos(x, y);
    }

    @Override
    public void init() {
        width = 32;
        height = 32;
        addCollider(true, true);
    }

    @Override
    public void update(float deltaTime) {

    }

    @Override
    public void onCollision(GameObject gameObject) {
        System.out.println("Collided with GameObject: " + gameObject.getClass().toString());
        if (level.equals("Scene 1")){
            SceneManager.switchScenes("TestScene", 2);
        } else if (level.equals("Scene 2")){
            SceneManager.switchScenes("TestScene2", 2);
        }


    }
}
