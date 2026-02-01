/**
 * Elevator Escape - World class
 *
 * @file World.java
 * @author Justin, Xuhua
 * @version 1.0
 */
package group06.elevatorescape;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import group06.elevatorescape.character.GameCharacter;
import group06.elevatorescape.location.Location;
import group06.elevatorescape.object.GameObject;
import group06.elevatorescape.object.Inventory;
import group06.elevatorescape.player.Player;

public class World {

    private List<Location> locations = new ArrayList<>();
    private List<GameObject> objects = new ArrayList<>();
    private List<GameCharacter> characters = new ArrayList<>();
    private Player player;

    /**
     * Constructor for World
     *
     * @param locations list of locations
     * @param objects list of objects
     * @param characters list of characters
     */
    public World(List<Location> locations, List<GameObject> objects, List<GameCharacter> characters) {
        this.locations = locations;
        this.objects = objects;
        this.characters = characters;
    }

    /**
     * Load world data from JSON files
     */
    @SuppressWarnings("CallToPrintStackTrace")
    public void loadWorld() {
        ObjectMapper mapper = new ObjectMapper();

        // load locations
        try (InputStream is = getClass().getResourceAsStream("/data/Locations.json")) {
            locations = mapper.readValue(
                    is,
                    new TypeReference<List<Location>>() {
            }
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        // create player
        player = new Player("You", this.getLocation("Floor 1"), new Inventory(), this);

        // load objects
        try (InputStream is = getClass().getResourceAsStream("/data/Objects.json")) {
            objects = mapper.readValue(
                    is,
                    new TypeReference<List<GameObject>>() {
            }
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Place objects in locations
        for (Location location : locations) {
            for (GameObject obj : objects) {
                if (obj.getLocation() == location.getFloor()) {
                    location.addObject(obj);
                }
            }
        }

        // load characters
        try (InputStream is = getClass().getResourceAsStream("/data/Characters.json")) {
            characters = mapper.readValue(
                    is,
                    new TypeReference<List<GameCharacter>>() {
            }
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        // dynamicly load char into locations from list
        for (Location location : locations) {
            for (GameCharacter ch : characters) {
                if (ch.getLocation() == location.getFloor()) {
                    location.addCharacter(ch);
                }
            }
        }
    }

    /**
     * Get object by ID
     *
     * @param id object ID
     * @return GameObject with matching ID or null if not found
     */
    public GameObject getObject(int id) {
        for (GameObject obj : objects) {
            if (obj.getId() == id) {
                return obj;
            }
        }
        return null;
    }

    /**
     * Get location by name
     *
     * @param name location name
     * @return Location with matching name or null if not found
     */
    public Location getLocation(String name) {
        for (Location location : locations) {
            if (location.getName().equals(name)) {
                return location;
            }
        }
        return null;
    }

    // ===== Getters =====
    public List<GameObject> getObjects() {
        return objects;
    }

    public List<Location> getLocations() {
        return locations;
    }

    public List<GameCharacter> getCharacters() {
        return characters;
    }

    public Player getPlayer() {
        return player;
    }
}
