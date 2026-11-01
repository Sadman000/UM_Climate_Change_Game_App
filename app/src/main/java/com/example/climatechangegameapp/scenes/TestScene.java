package com.example.climatechangegameapp.scenes;

import com.example.climatechangegameapp.Player;
import com.example.climatechangegameapp.R;
import com.example.climatechangegameapp.Scene;
import com.example.climatechangegameapp.SpriteManager;

public class TestScene extends Scene {

    public TestScene()
    {
        super(1920, 1080);
        addGameObject("Player", new Player(10, 200));
    }

    public void init()
    {
        super.init();
        this.backdrop = SpriteManager.get(R.drawable.map);
    }


}
