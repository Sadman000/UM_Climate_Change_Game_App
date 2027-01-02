package com.appengers.climatechangegameapp.dialoguehandling;

/**
 * The names of all Characters that exist in our game
 * @author Sadra
 */
public enum Characters {
    JOHN("John"),
    FARIS("Faris"),
    MEI("Mei"),
    ADAM("Adam"),
    ENCIK_RAZAK("Encik Razak");

    // access name
    public final String name;
    private Characters(String name){
        this.name = name;
    }
}
