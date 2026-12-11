package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Player;
import com.appengers.climatechangegameapp.R;
import com.appengers.climatechangegameapp.Scene;
import com.appengers.climatechangegameapp.SpriteManager;
import com.appengers.climatechangegameapp.dialoguehandling.DialogueEvent;
import com.appengers.climatechangegameapp.gameplay.Collider;
import com.appengers.climatechangegameapp.gameplay.Empty;
import com.appengers.climatechangegameapp.gameplay.GameObject;
import com.appengers.climatechangegameapp.weather.WeatherType;

public class TestScene extends Scene {

    public TestScene()
    {
        super(1920, 1080);
        weather = WeatherType.RAIN;
        addGameObject("Player", new Player(10, 200));
        addGameObject(new Empty() {
            @Override
            public void init() {
                super.init();
                DialogueEvent event = new DialogueEvent("JohnDialogueEventDemo.json");
                event.onEventEnd(this::testMethod);
                event.startEvent();
            }
            private void testMethod()
            {
                System.out.println("This is an event end test");
            }
        });

        addGameObject(new Empty() {
            @Override
            public void init() {
                super.init();
                this.width = 48;
                this.height = 48;
                collider = new Collider(this, true, false);
                collider.setDrawOutline(true);
                setPos(64, 32);
            }
        });
    }

    public void init()
    {
        super.init();
        this.backdrop = SpriteManager.get(R.drawable.map);
    }


}
