package com.appengers.climatechangegameapp;

import java.util.ArrayList;

import com.appengers.climatechangegameapp.gameplay.Collidable;
import com.appengers.climatechangegameapp.gameplay.Collider;
import com.appengers.climatechangegameapp.gameplay.ColliderGroup;
import com.appengers.climatechangegameapp.gameplay.GameObject;

/**
 * The {@code CollisionManager} contains all {@link Collider} instances in a Scene via an {@link ArrayList}
 * and handles the collisions between them.
 *
 * @author Sadra
 */
public class CollisionManager {
    private static final ArrayList<Collider> colliders = new ArrayList<>();

    // if a gameobject decides to remove its collider via an onCollision() method, it will cause an
    // error since the checkCollisions loop is still running. Therefor we add the colliders to a queue
    // and delete them after the loop is done.
    private static ArrayList<Collider> removeQueue = new ArrayList<>();

    private static ArrayList<Collider> addQueue = new ArrayList<>();

    public static void addCollider(Collider collider){
        if (!colliders.contains(collider)){ // prevent duplicate entry
            addQueue.add(collider);
        }
    }

    public static void addColliderGroup(ColliderGroup colliderGroup){
        for (Collider collider : colliderGroup.getColliders()){
            addCollider(collider);
        }
    }

    public static void removeColliderGroup(ColliderGroup colliderGroup){
        for (Collider collider : colliderGroup.getColliders()){
            removeCollider(collider);
        }
    }

    public static void removeCollider(Collider collider){
        if (collider != null){
            removeQueue.add(collider);
        }
    }

    private static void handlePendingColliderActions(){
        colliders.addAll(addQueue);
        addQueue.clear();
        colliders.removeAll(removeQueue);
        removeQueue.clear();
    }

    public static void clearColliders(){
        colliders.clear();
        removeQueue.clear();
        addQueue.clear();
    }

    /**
     * Loop through the colliders {@link ArrayList} twice, once with {@link Collider} collider1 and
     * a second time with {@link Collider} collider2, where we check if collider1 collides with collider2
     * and collider1 is a movable object (non-static) and collider2 is either a static or non-static objects.
     * This method should run after the update method in a scene
     */

    // TODO: change collision logic to use indexes instead of objects to remove duplicate collision checks via j = i + 1

    public static void checkCollisions()
    {
        for (Collider collider1 : colliders)
        {
            // static colliders don't need to do their own collision check as they dont move around.
            // other colliders will check for them. collider1 will be the 'main' collider checking
            // for other colliders. Also no need to check collisions for colliders that are about
            // to be deleted.
            if (collider1.isStatic() || removeQueue.contains(collider1)){
                continue;
            }
            for (Collider collider2 : colliders)
            {
                // prevent self collisions by checking if the colliders belong to the same collider group
                if (collider1.getParentGameObject() == collider2.getParentGameObject()){
                    continue;
                }
                if (collider1.isCollidingWith(collider2)){
                    // push the object out only if both are not triggers
                    // though the moving collider should technically never be a trigger
                    if (!collider1.isTrigger() && !collider2.isTrigger()){
                        pushObjectOutOfCollider(collider1, collider2);
                    }

                    if (collider1.getParentGameObject() instanceof Collidable){
                        // call the onCollision method of collider1 with collider2's gameobject as
                        // the argument. Do the same for collider2 (if instanceof Collider as well)
                        ((Collidable) collider1.getParentGameObject()).onCollision(collider2.getParentGameObject());
                    }
                    if (collider2.getParentGameObject() instanceof Collidable){
                        ((Collidable) collider2.getParentGameObject()).onCollision(collider1.getParentGameObject());
                    }
                }
            }
        }
        // once loop is done handle removals
        handlePendingColliderActions();
    }

    /**
     *
     * Calculate how far the gameobject has to move in each direction to get out of the
     * collider, then move in the direction with the minimum distance
     *
     * @param c1 the {@link GameObject}'s collider currently inside another {@link Collider}
     * @param c2 the collider overlapping with the gameobject's collider
     */
    private static void pushObjectOutOfCollider(Collider c1, Collider c2)
    {
        GameObject gameObject = c1.getParentGameObject();

        // calculate the distance required to escape in each direction
        float left = c1.getX() + c1.getWidth() - c2.getX();
        float right = c2.getX() + c2.getWidth() - c1.getX();
        float up = c1.getY() + c1.getHeight() - c2.getY();
        float down = c2.getY() + c2.getHeight() - c1.getY();

        // find the smallest distance
        float min = Math.min(Math.min(left, right), Math.min(up, down));

        // do nothing if the objects are not overlapping
        if (min <= 0) {
            return;
        }

        // resolve the collision along only one direction
        if (min == left) {
            gameObject.setX(gameObject.getX() - left);
        }
        else if (min == right) {
            gameObject.setX(gameObject.getX() + right);
        }
        else if (min == up) {
            gameObject.setY(gameObject.getY() - up);
        }
        else {
            gameObject.setY(gameObject.getY() + down);
        }


    }
}
