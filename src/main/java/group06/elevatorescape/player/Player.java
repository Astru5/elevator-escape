/**
 * Elevator Escape - Player class
 *
 * @file Player.java
 * @author Justin
 * @version 1.0
 */
package group06.elevatorescape.player;

import group06.elevatorescape.World;
import group06.elevatorescape.character.GameCharacter;
import group06.elevatorescape.location.Location;
import group06.elevatorescape.object.GameObject;
import group06.elevatorescape.object.Inventory;

/**
 * File contains logic for player Contains multiple methods to handle
 * interactions from user
 */
public class Player {

    private final String name;
    private final World world;
    private Location currentLocation;
    private final Inventory inventory;

    // the object the player can currently interact with
    // (can only open a locked door if current object is the key)
    private GameObject currentObject;

    /**
     * Constructor for Player
     *
     * @param name the name of the player
     * @param currentLocation the starting location of the player
     * @param inventory the inventory of the player
     * @param world the game world
     */
    public Player(String name, Location currentLocation, Inventory inventory, World world) {
        this.name = name;
        this.currentLocation = currentLocation;
        this.inventory = inventory;
        currentObject = null;
        this.world = world;
    }

    /**
     * Move player to a new location
     *
     * @param loc the new location to move to
     */
    public void moveTo(Location loc) {
        this.currentLocation = loc;
    }

    /**
     * Interact with a character
     *
     * @param target the character to interact with
     * @return the interaction response, or null if no interaction
     */
    public String interact(GameCharacter target) {
        // Check if there is a target
        if (target == null) {
            System.out.println("There's no one to interact with.");
            return null;
        }

        // Request interaction phrase
        String reply = target.interact(this, world);
        if (reply != null && !reply.isEmpty()) {
            return (reply);
        }

        return null;
    }

    /**
     * Pick up an object
     *
     * @param obj the object to pick up
     */
    public void pickUp(GameObject obj) {
        // Check if the object is pickable
        if (!obj.isPickable()) {

            System.out.println("You cannot pick up the " + obj.getName() + ".");
            return;
        }

        // Pick up the object by adding to inventory and removing from world
        inventory.add(obj);
        currentLocation.removeObject(obj);

        System.out.println("Picked up: " + obj.getName());
    }

    /**
     * Use an object from inventory
     *
     * @param obj the object to use
     */
    public void use(GameObject obj) {
        // remove object from inventory
        inventory.remove(obj);
        System.out.println("Used: " + obj.getName());
    }

    /**
     * Sets the current object the player can interact with.
     *
     * @param currentObject the game object to set as current
     */
    public void setCurrentObject(GameObject currentObject) {
        this.currentObject = currentObject;
    }

    // ===== Getters =====
    public GameObject getCurrentObject() {
        return currentObject;
    }

    public String getName() {
        return name;
    }

    public Location getCurrentLocation() {
        return currentLocation;
    }

    public Inventory getInventory() {
        return inventory;
    }

}
