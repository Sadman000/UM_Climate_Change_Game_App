package com.appengers.climatechangegameapp.scenes;

import com.appengers.climatechangegameapp.Scene;
import com.appengers.climatechangegameapp.SpriteManager;
import com.appengers.climatechangegameapp.gameplay.GameObject;
import com.appengers.climatechangegameapp.gameplay.objects.campus.SceneBarriers;
import com.appengers.climatechangegameapp.weather.WeatherType;

/** Fixed 640 x 360 scenes. Objects are created once, only when the scene is first entered. */
public abstract class CampusScene extends Scene {
    private final String backdropAsset;

    protected CampusScene(String name, String backdropFile, WeatherType weather) {
        super(name, 640, 360);
        backdropAsset = "images/backdrops/" + backdropFile + ".png";
        setWeather(weather);
    }

    @Override
    public final void init() {
        if (isInitialized()) return;
        backdrop = SpriteManager.getSprite(backdropAsset);
        populate();
        SceneBarriers barriers = new SceneBarriers();
        // Keep the player's feet inside the scene even when the camera cannot scroll.
        barriers.box(-32, -32, 32, 424).box(640, -32, 32, 424);
        barriers.box(0, -32, 640, 32).box(0, 360, 640, 32);
        addBarriers(barriers);
        place("SceneBarriers", barriers);
        super.init();
        camera.fitToScene();
    }

    protected abstract void populate();

    protected void addBarriers(SceneBarriers barriers) {}

    // All object insertion goes through here. If your engine API was renamed, adapt this one method.
    protected final void place(String id, GameObject object) {
        addGameObject(id, object);
    }

    @Override
    public void onEnter() {
        camera.fitToScene();
        GameObject player = findGameObjectById("Player");
        if (player != null) player.setPos(player.getX(), player.getY()); // sync saved player coordinates
    }
}
