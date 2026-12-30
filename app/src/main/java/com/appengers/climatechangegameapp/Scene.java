package com.appengers.climatechangegameapp;

// Some import were not in use
//import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import com.appengers.climatechangegameapp.dialoguehandling.DialogueManager;
//import com.appengers.climatechangegameapp.dialoguehandling.DialogueView;
//import com.appengers.climatechangegameapp.gameplay.Collider;
import com.appengers.climatechangegameapp.gameplay.ColliderGroup;
import com.appengers.climatechangegameapp.gameplay.GameObject;
import com.appengers.climatechangegameapp.weather.WeatherType;
import com.appengers.climatechangegameapp.gameplay.InteractionSystem;
import com.appengers.climatechangegameapp.dialoguehandling.DialogueView;
import com.appengers.climatechangegameapp.gameplay.Collider;
import com.appengers.climatechangegameapp.gameplay.ColliderGroup;
import com.appengers.climatechangegameapp.gameplay.GameObject;
import com.appengers.climatechangegameapp.weather.WeatherType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;

/**
 * The scene class is used to handle different scenes in the game. Each area in the game will be its
 * own scene, including even the main menu. Each Scene consists of a backdrop image and a list of
 * {@link GameObject}s which will be rendered and initialized in the scene
 *
 * @author Sadra
 */
public abstract class Scene {



    protected int sceneWidth;
    protected int sceneHeight;

    protected Camera camera;
    // each gameobject will have an ID
    protected HashMap<String,GameObject> gameObjects = new HashMap<>();
    private final ArrayList<GameObject> renderOrder = new ArrayList<>();
    // prevent updating the renderOrder list every draw update
    protected boolean renderOrderNeedChanging = false;

    protected Sprite backdrop;

    protected volatile WeatherType weather = WeatherType.CLEAR;

    private boolean initialized = false;

    // The name of the Scene which is displayed in game
    private String sceneName;

    public Scene(String sceneName, int sceneWidth, int sceneHeight){
        if (sceneWidth <= 0 || sceneHeight <= 0){
            throw new IllegalArgumentException("Scene Width and Scene Height should not be 0 or less than 0!");
        }
        if (sceneName.isBlank()){
            throw new IllegalArgumentException("Scene Name and ID cannot be blank!");
        }
        this.sceneName = sceneName;
        this.sceneWidth = sceneWidth;
        this.sceneHeight = sceneHeight;
        camera = new Camera(this);
    }

    //TODO: add a seperate onInit() method so users don't have to write super.init() each time
    /**
     * The init() method will call the init() method of all {@link GameObject}s stored in the scene.
     * Will be called once when the scene is loaded.
     */
    public void init(){
        for (GameObject gameObject: gameObjects.values()){
            gameObject.init();
        }
        initialized = true;
    }

    /**
     * The enter() method will be called for every subsequent visit to a scene after it has been initialized.
     * Cannot be overridden
     */
    public final void enter(){ // final prevents child classes from overriding this method
        if (!initialized){
            init();
        } else {
            // gameobject data is not deleted when scenes change, but CollisionManager and AnimationManager references
            // are removed. So we rebuild them

            for (GameObject gameObject : gameObjects.values()){
                ColliderGroup colliderGroup = gameObject.getColliderGroup();
                AnimationHandler animationHandler = gameObject.getAnimationHandler();

                if (colliderGroup != null){
                    CollisionManager.addColliderGroup(colliderGroup);
                }
                if (animationHandler != null){
                    AnimationManager.addAnimationHandler(animationHandler);
                }
            }
        }

        onEnter(); // call the user's custom code
    }

    /**
     * This method is called everytime the scene is loaded. Code for custom scene behaviour is written here.
     */
    public void onEnter(){}

    /**
     * The exit method is called when the scene is about to switch to another scene. Variables are
     * deinitialized here including clearing the {@link AnimationManager} and {@link CollisionManager} lists.
     * Cannot be overridden.
     */
    public final void exit(){
        onExit(); // call the user's custom code

        AnimationManager.clearAnimations();
        CollisionManager.clearColliders();
    }

    /**
     * This method is called everytime the scene is exited. Custom code can be written here.
     */
    public void onExit(){}

    /**
     * The update() method will be called once every frame and will call the update() method of all
     * {@link GameObject}s in the scene as well as checking the collisions in the scene via {@link CollisionManager}
     * and updates the animations of all gameobjects via {@link AnimationManager}
     * @param deltaTime the time taken to go from one frame to another
     */
    public void update(float deltaTime){
        // consume before the dialogue check so a stale press can't fire later
        boolean interactPressed = Input.consumeInteractPress();
        if (DialogueManager.isDialogueRunning()){
            return;
        }
        for (GameObject gameObject : gameObjects.values()){
            gameObject.update(deltaTime);
        }
        CollisionManager.checkCollisions();
        AnimationManager.update(deltaTime);
        InteractionSystem.update(gameObjects.values(), interactPressed);

    }

    public void draw(Canvas canvas, Paint paint){

        if (backdrop != null){

            // scale the background image to the size of the scene according to its aspect ratio and
            // will crop later
            float scaleX = (float) sceneWidth / backdrop.getWidth();
            float scaleY = (float) sceneHeight / backdrop.getHeight();
            // we want to scale to the largest size and will crop later
            float scale = Math.max(scaleX, scaleY);

            float width = backdrop.getWidth() * scale;
            float height = backdrop.getHeight() * scale;

            RectF dest = new RectF(0, 0, width, height);

            canvas.save();
            // crop the background image from the top left as a starting position. Crop out the
            // bottom or right side of the image
            canvas.clipRect(0, 0, sceneWidth, sceneHeight);

            canvas.drawBitmap(backdrop.getBitmap(), null, dest, paint);
            canvas.restore();
        }

        // draw gameobjects by their order
        if (renderOrderNeedChanging) {
            renderOrder.clear();
            renderOrder.addAll(gameObjects.values());
            renderOrderNeedChanging = false;
        }

        renderOrder.sort(
                Comparator.comparingInt(GameObject::getRenderLayer)
                        .thenComparingDouble(
                                obj -> obj.getY() + obj.getHeight())
        );

        for (GameObject gameObject : renderOrder) {
            gameObject.draw(canvas, paint);
        }

    }

    /**
     * Add a {@link GameObject} into the scene. The gameobject will have no position argument passed to it,
     * so ensure the init() method of the gameobject sets its position
     * @param id The ID given to the {@link GameObject} so that it can be called via the
     * {@code findGameObjectByID(String id)} method
     * @param gameObject The {@link GameObject} to be added to the scene
     */
    public void addGameObject(String id, GameObject gameObject){
        gameObjects.put(id, gameObject);
        renderOrderNeedChanging = true;
    }

    /**
     * Add a {@link GameObject} into the scene. The gameobject will have no position argument passed to it,
     * so ensure the init() method of the gameobject sets its position
     * @param id The ID given to the {@link GameObject} so that it can be called via the
     * {@code findGameObjectByID(String id)} method
     * @param gameObject The {@link GameObject} to be added to the scene
     * @param layer The render layer of the {@link GameObject}
     */
    public void addGameObject(String id, GameObject gameObject, int layer){
        gameObject.setRenderLayer(layer);
        addGameObject(id, gameObject);
    }

    /**
     * Add a {@link GameObject} into the scene
     * @param id The ID given to the {@link GameObject} so that it can be called via the
     * {@code findGameObjectByID(String id)} method
     * @param gameObject The {@link GameObject} to be added to the scene
     * @param startX The initial X position of the GameObject when it's loaded into the scene
     * @param startY The initial Y position of the GameObject when it's loaded into the scene
     */
    public void addGameObject(String id, GameObject gameObject, float startX, float startY){
        gameObject.setPos(startX, startY);
        addGameObject(id, gameObject);
    }

    /**
     * Add a {@link GameObject} into the scene
     * @param id The ID given to the {@link GameObject} so that it can be called via the
     * {@code findGameObjectByID(String id)} method
     * @param gameObject The {@link GameObject} to be added to the scene
     * @param startX The initial X position of the GameObject when it's loaded into the scene
     * @param startY The initial Y position of the GameObject when it's loaded into the scene
     * @param layer The render layer of the {@link GameObject}
     */
    public void addGameObject(String id, GameObject gameObject, float startX, float startY, int layer){
        gameObject.setPos(startX, startY);
        gameObject.setRenderLayer(layer);
        addGameObject(id, gameObject);
    }

    // automatically assign an id if the user didnt give one
    // good for when you want to add many gameobjects that you dont care about

    /**
     * Add a {@link GameObject} into the scene with an auto generated ID. Useful if you wish to add
     * gameobjects into the scene that will not need to be called later.
     * @param gameObject The {@link GameObject} to be added to the scene
     */
    public void addGameObject(GameObject gameObject){
        // add prefix before gameobject to show the id was generated by the program
        // regex is safer but this should do for now
        String name = "GGen_" + gameObject.getClass().getName();
        // check how many duplicates exists and name accordingly
        int duplicates = 0;
        for(String id : gameObjects.keySet())
        {
            if (id.contains(name)){
                duplicates++;
            }
        }
        if (duplicates == 0){
            addGameObject(name, gameObject);
            //gameObjects.put(name, gameObject);
        } else {
            addGameObject(name+"."+duplicates, gameObject);
            //gameObjects.put(name+"."+duplicates, gameObject);
        }

    }

    public WeatherType getWeather() {
        return weather;
    }

    public void setWeather(WeatherType weather) {
        this.weather = weather;
    }

    public int getSceneWidth() {
        return sceneWidth;
    }

    public int getSceneHeight() {
        return sceneHeight;
    }

    /**
     * Search the scene for a {@link GameObject} via its ID.
     * @param id The ID given to the GameObject when adding it to the scene
     * @return The GameObject with the given ID
     */
    public GameObject findGameObjectById(String id)
    {
        for (String idKey : gameObjects.keySet())
        {
            if (idKey.equals(id)){
                return gameObjects.get(id);
            }
        }
        return null;
    }

    public Camera getCamera() {
        return camera;
    }

    public boolean isInitialized() {
        return initialized;
    }

    public String getSceneName() {
        return sceneName;
    }
}
