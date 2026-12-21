package com.appengers.climatechangegameapp.gameplay;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ColliderGroup {

    private GameObject parent;
    private ArrayList<Collider> colliders = new ArrayList<>();

    private boolean drawOutline = false;

    public ColliderGroup(GameObject parent){
        this.parent = parent;
    }

    public Collider addCollider(GameObject parent, float width, float height, float offsetX,
                                float offsetY, boolean isStatic, boolean isTrigger){

        Collider collider = new Collider(parent, width, height, offsetX, offsetY, isStatic, isTrigger);
        colliders.add(collider);
        return collider;
    }

    public Collider removeCollider(Collider collider){
        Collider temp = collider;
        colliders.remove(collider);
        return temp;
    }

    public void removeColliders(){
        colliders.clear();
    }

    public GameObject getParent() {
        return parent;
    }

    public List<Collider> getColliders() {
        // using Collections.unmodifiableList prevents other objects from modifying the colliders array
        return Collections.unmodifiableList(colliders);
    }

    public void setDrawOutline(boolean drawOutline){
        this.drawOutline = drawOutline;
        for (Collider collider : colliders){
            collider.setDrawOutline(drawOutline);
        }
    }

    public boolean getDrawOutline(){
        return drawOutline;
    }
}
