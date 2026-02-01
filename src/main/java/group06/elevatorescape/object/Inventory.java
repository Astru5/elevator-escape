/**
 * Elevator Escape - Inventory class
 *
 * @file Inventory.java
 * @author Justin
 * @version 1.0
 */
package group06.elevatorescape.object;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * File contains logic for game objects Contains multiple methods to handle how
 * items are treated in inventory
 */
public class Inventory {

    private final List<GameObject> items = new ArrayList<>();

    /**
     * Adds an item to the inventory if it is pickable
     *
     * @param item the item to add
     * @throws NullPointerException if item is null
     */
    public void add(GameObject item) throws NullPointerException {
        Objects.requireNonNull(item, "item must not be null");
        if (item.isPickable()) {
            items.add(item);
        }
    }

    /**
     * Removes an item from the inventory
     *
     * @param item the item to remove
     * @throws NullPointerException if item is null
     */
    public void remove(GameObject item) throws NullPointerException {
        Objects.requireNonNull(item, "item must not be null");
        items.remove(item);
    }

    /**
     * Returns a list of all the items in the inventory
     *
     * @return a list of game objects in the inventory
     */
    public List<GameObject> listItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Helper method to find an item by name
     *
     * @param name the name of the item to find
     * @return the GameObject if found, null otherwise
     * @throws NullPointerException if name is null
     */
    protected GameObject getItemByName(String name) throws NullPointerException {
        Objects.requireNonNull(name, "name must not be null");
        for (GameObject obj : items) {
            if (obj.getName().equalsIgnoreCase(name)) {
                return obj;
            }
        }
        return null;
    }

    /**
     * Retrieves an item by name without removing it
     *
     * @param name item name
     * @return the found GameObject, or null if not found
     * @throws NullPointerException if name is null
     */
    public GameObject retrieve(String name) throws NullPointerException {
        Objects.requireNonNull(name, "name must not be null");
        return getItemByName(name);
    }

    /**
     * Checks if the inventory contains an item with the same name
     *
     * @param item the item to check for
     * @return true if the item is found, false otherwise
     * @throws NullPointerException if item is null
     */
    public boolean has(GameObject item) throws NullPointerException {
        Objects.requireNonNull(item, "item must not be null");
        return getItemByName(item.getName()) != null;
    }

    /**
     * Get the number of items in the inventory
     *
     * @return the size of the inventory
     */
    public int size() {
        return items.size();
    }
}
