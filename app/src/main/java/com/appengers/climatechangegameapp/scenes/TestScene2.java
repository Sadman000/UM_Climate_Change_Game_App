package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Player;
import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.Scene;
import com.appengers.climatechangegameapp.Sprite;
import com.appengers.climatechangegameapp.SpriteManager;
import com.appengers.climatechangegameapp.gameplay.Empty;
import com.appengers.climatechangegameapp.gameplay.objects.campus.portal;

public class TestScene2 extends Scene {

    public TestScene2()
    {
        super("TestScene2", 1920, 1080);
        addGameObject("Player", new Player(10, 200));
        addGameObject(new Empty(){
            @Override
            public void init() {
                super.init();
                setPos(50, 50);
                height = 32;
                width = 32;
                addCollider();
                colliderGroup.setDrawOutline(true);
            }
        });
        addGameObject("portal", new portal("Scene 1", 200, 100));
    }

    @Override
    public void init() {
        super.init();
        this.backdrop = new Sprite(SpriteManager.get(R.drawable.map));
        camera.setTarget(findGameObjectById("Player"));
    }
}
