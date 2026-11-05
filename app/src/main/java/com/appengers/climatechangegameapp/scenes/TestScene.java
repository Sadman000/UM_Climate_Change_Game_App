package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Player;
import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.Scene;
import com.appengers.climatechangegameapp.SpriteManager;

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
