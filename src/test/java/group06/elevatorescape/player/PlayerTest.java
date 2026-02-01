/**
 * Elevator Escape - Player Unit Tests
 *
 * @file PlayerTest.java
 * @author Xuhua
 * @version 1.0
 */
package group06.elevatorescape.player;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import group06.elevatorescape.World;
import group06.elevatorescape.character.GameCharacter;
import group06.elevatorescape.location.Location;
import group06.elevatorescape.object.GameObject;
import group06.elevatorescape.object.Inventory;

/**
 * Unit tests for Player class
 */
class PlayerTest {

    private Player player;
    private World world;
    private Location loc1;
    private Location loc2;

    @BeforeEach
    @SuppressWarnings("unused")
    void setup() {
        // Minimal working world (no JSON loading)
        world = new World(
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>()
        );

        loc1 = new Location();
        loc1.setId(1);
        loc1.setLocation(1);
        loc1.setName("Hallway");
        loc1.setDescription("A quiet hallway");
        loc1.setImage("hall.png");

        loc2 = new Location();
        loc2.setId(2);
        loc2.setLocation(2);
        loc2.setName("Lobby");
        loc2.setDescription("A bright lobby");
        loc2.setImage("lobby.png");

        world.getLocations().add(loc1);
        world.getLocations().add(loc2);

        player = new Player("Tester", loc1, new Inventory(), world);
    }

    private GameObject obj(int id, String name, boolean pickable) {
        return new GameObject(
                id,
                loc1.getFloor(),
                name,
                pickable,
                null,
                0,
                0,
                name + ".png",
                1,
                null
        );
    }

    // -------------------------------------------------------------
    // Constructor & Getters
    // -------------------------------------------------------------
    @Test
    void constructor_setsFieldsCorrectly() {
        assertEquals("Tester", player.getName());
        assertEquals(loc1, player.getCurrentLocation());
        assertNotNull(player.getInventory());
    }

    // -------------------------------------------------------------
    // Move To location
    // -------------------------------------------------------------
    @Test
    void moveTo_changesCurrentLocation() {
        player.moveTo(loc2);
        assertEquals(loc2, player.getCurrentLocation());
    }

    // -------------------------------------------------------------
    // Current object interactions
    // -------------------------------------------------------------
    @Test
    void setCurrentObject_updatesCorrectly() {
        GameObject key = obj(1, "Key", true);
        player.setCurrentObject(key);

        assertEquals(key, player.getCurrentObject());
    }

    // -------------------------------------------------------------
    // Pick Up item
    // -------------------------------------------------------------
    @Test
    void pickUp_pickable_addsToInventory_andRemovesFromLocation() {
        GameObject key = obj(1, "Key", true);
        loc1.addObject(key);

        player.pickUp(key);

        assertTrue(player.getInventory().has(key));
        assertFalse(loc1.getObjects().contains(key));  // removed from location
    }

    @Test
    void pickUp_unpickable_doesNothing() {
        GameObject door = obj(2, "Door", false);
        loc1.addObject(door);

        player.pickUp(door);

        assertFalse(player.getInventory().has(door));
        assertTrue(loc1.getObjects().contains(door));  // stays in location
    }

    // -------------------------------------------------------------
    // Use item
    // -------------------------------------------------------------
    @Test
    void use_removesItemFromInventory() {
        GameObject key = obj(1, "Key", true);

        player.getInventory().add(key);  // simulate already picked up

        player.use(key);

        assertFalse(player.getInventory().has(key));
    }

    // -------------------------------------------------------------
    // Interact with NPC
    // -------------------------------------------------------------
    @Test
    void interact_nullTarget_returnsNull() {
        assertNull(player.interact(null));
    }

    @Test
    void interact_characterReturnsMessage_returnsThatMessage() {

        GameCharacter npc = new GameCharacter(
                10,
                loc1.getFloor(),
                "Bob",
                "Guard",
                "Bring me something",
                List.of("Thanks"),
                List.of(),
                null,
                0, 0,
                "",
                1
        );

        world.getCharacters().add(npc);

        // Minimal stub: NPC always responds with a fixed message
        GameCharacter talkingNpc = new GameCharacter(
                11,
                loc1.getFloor(),
                "Sam",
                "Guide",
                null,
                List.of("Hi!"),
                List.of(),
                null,
                0, 0,
                "",
                1
        ) {
            @Override
            public String interact(Player p, World w) {
                return "Hello traveler.";
            }
        };

        String response = player.interact(talkingNpc);

        assertEquals("Hello traveler.", response);
    }

    @Test
    void interact_characterReturnsEmptyString_returnsNull() {
        GameCharacter npc = new GameCharacter(
                12,
                loc1.getFloor(),
                "Silent",
                "Does not talk",
                null,
                List.of(),
                List.of(),
                null,
                0, 0,
                "",
                1
        ) {
            @Override
            public String interact(Player p, World w) {
                return "";  // empty → should return null
            }
        };

        assertNull(player.interact(npc));
    }
}
