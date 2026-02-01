/**
 * Elevator Escape - Location class
 *
 * @file Location.java
 * @author Justin
 * @version 1.0
 */
package group06.elevatorescape.location;

import java.util.ArrayList;
import java.util.List;

import group06.elevatorescape.character.GameCharacter;
import group06.elevatorescape.object.GameObject;

public class Location {

    private int id;
    private int floor;
    private String name;
    private String description;
    private String imagePath;
    private List<GameObject> objects = new ArrayList<>();
    private List<GameCharacter> characters = new ArrayList<>();

    /**
     * Empty constructor for Location for JSON parsing
     */
    public Location() {
        // for json loading
    }

    /**
     * Constructor for Location
     *
     * @param id the unique identifier for the location
     * @param floor the floor number where the location is situated
     * @param name the name of the location
     * @param description a brief description of the location
     * @param imagePath the path to an image representing the location
     */
    public Location(int id, int floor, String name, String description, String imagePath) {
        this.id = id;
        this.floor = floor;
        this.name = name;
        this.description = description;
        this.imagePath = imagePath;
    }

    /**
     * Provides a description of the location
     *
     * @return description of the location
     */
    public String describe() {
        return description;
    }

    /**
     * Adds a character to the location
     *
     * @param character the character to add
     */
    public void addCharacter(GameCharacter character) {
        characters.add(character);
    }

    /**
     * Adds an object to the location
     *
     * @param obj the object to add
     */
    public void addObject(GameObject obj) {
        objects.add(obj);
    }

    /**
     * Removes an object from the location
     *
     * @param obj the object to remove
     */
    public void removeObject(GameObject obj) {
        objects.remove(obj);
    }

    // ===== Setters =====
    public void setId(int id) {
        this.id = id;
    }

    public void setLocation(int floor) {
        this.floor = floor;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setImage(String imagePath) {
        this.imagePath = imagePath;
    }

    // ===== Getters =====
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getDescription() {
        return description;
    }

    public List<GameObject> getObjects() {
        return new ArrayList<>(objects);
    }

    public List<GameCharacter> getCharacters() {
        return new ArrayList<>(characters);
    }

    public int getFloor() {
        return floor;
    }
}
