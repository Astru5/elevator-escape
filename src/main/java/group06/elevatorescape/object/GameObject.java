/**
 * Elevator Escape - GameObject class
 *
 * @file GameObject.java
 * @author Justin
 * @version 1.0
 */
package group06.elevatorescape.object;

import java.util.ArrayList;

import group06.elevatorescape.World;
import group06.elevatorescape.player.Player;

/**
 * Represents a game object that can optionally require another object to be
 * used. Designed to allow clean testing and separation of UI concerns.
 */
public class GameObject {

    private int id;
    private int location; // floor the item is located (-1 for basement) (0 for not shown)
    private String name;
    private boolean pickable;
    private Integer requiredItem;
    private Integer x;
    private Integer y;
    private String imagePath;
    private Integer size;
    private ArrayList<Integer> gives;

    /**
     * Empty constructor for GameObject for JSON parsing
     */
    public GameObject() {
    }

    /**
     * Constructor for GameObject
     *
     * @param id unique identifier
     * @param location floor the item is located (-1 for basement) (0 for not
     * shown)
     * @param name the item name
     * @param pickable true if the item can be picked up by the player
     * @param requiredItem an item required to activate this one, or null if
     * none
     * @param x the x-coordinate of the object
     * @param y the y-coordinate of the object
     * @param imagePath path to the object's image
     * @param size the size of the object
     * @param gives list of item IDs this object gives after being used
     * @throws IllegalArgumentException
     */
    public GameObject(
            int id,
            int location,
            String name,
            boolean pickable,
            Integer requiredItem,
            Integer x,
            Integer y,
            String imagePath,
            Integer size,
            ArrayList<Integer> gives
    ) throws IllegalArgumentException {
        if (id < 0) {
            throw new IllegalArgumentException("id cannot be negative");
        } else {
            this.id = id;
        }
        if (name == null) {
            throw new IllegalArgumentException("name cannot be null");
        } else {
            this.name = name;
        }
        this.location = location;
        this.name = name;
        this.pickable = pickable;
        this.requiredItem = requiredItem;
        this.x = x;
        this.y = y;
        this.imagePath = imagePath;
        this.size = size;
        this.gives = gives;
    }

    /**
     * Attempts to use this object with the player's currently selected item
     *
     * @param player the player attempting the action
     * @param world the game world
     * @return a descriptive outcome message
     */
    public String useBy(Player player, World world) throws NullPointerException {
        if (player == null) {
            throw new NullPointerException("player cannot be null");
        }

        if (requiredItem == null) {
            return applyEffect();
        }

        if (player.getCurrentObject() != null && requiredItem == player.getCurrentObject().getId()) {
            GameObject req = world.getObject(requiredItem);
            player.use(req);
            String total = "";

            if (gives != null) {
                ArrayList<Integer> toGive = new ArrayList<>(gives);
                for (Integer giveId : toGive) {
                    GameObject pickup = world.getObject(giveId);
                    if (pickup != null) {
                        player.pickUp(pickup);
                        total += (pickup.getName() + " ");
                    }
                }

                gives.clear();

                String item = req.getName();
                this.requiredItem = null;
                return "You used " + item + " on " + name + " and received " + total + ".";
            }

            String item = req.getName();
            this.requiredItem = null;
            return "You used " + item + " on " + name + ".";
        }

        return "You need " + world.getObject(requiredItem).getName() + " to use the " + name + ".";
    }

    /**
     * Default effect if the object has no special behavior
     *
     * @return description of the default effect
     */
    public String applyEffect() {
        return "Nothing happens.";
    }

    // ===== Setters =====
    public void setId(int id) {
        this.id = id;
    }

    public void setLocation(int location) {
        this.location = location;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPickable(boolean pickable) {
        this.pickable = pickable;
    }

    public void setRequiredItem(Integer requiredItem) {
        this.requiredItem = requiredItem;
    }

    public void setX(Integer x) {
        this.x = x;
    }

    public void setY(Integer y) {
        this.y = y;
    }

    public void setImage(String imagePath) {
        this.imagePath = imagePath;
    }

    public void setSize(Integer size) {
        this.size = size;
    }

    public void setGives(ArrayList<Integer> gives) {
        this.gives = gives;
    }

    // ===== Getters =====
    public int getId() {
        return id;
    }

    public int getLocation() {
        return location;
    }

    public String getName() {
        return name;
    }

    public boolean isPickable() {
        return pickable;
    }

    public Integer getRequiredItem() {
        return requiredItem;
    }

    public Integer getX() {
        return x;
    }

    public Integer getY() {
        return y;
    }

    public String getImagePath() {
        return imagePath;
    }

    public Integer getSize() {
        return size;
    }

    /**
     * Returns the list of item IDs that this object gives when used
     *
     * @return a list of item IDs
     */
    public ArrayList<Integer> getGives() {
        return gives;
    }

    /**
     * Checks if this object gives any items when used
     *
     * @return true if the object gives items, false otherwise
     */
    public Boolean hasGives() {
        return (gives != null && !gives.isEmpty());
    }
}
