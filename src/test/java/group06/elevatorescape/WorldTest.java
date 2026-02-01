/**
 * Elevator Escape - World Unit Tests
 *
 * @file WorldTest.java
 * @author Xuhua
 * @version 1.0
 */
package group06.elevatorescape;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import group06.elevatorescape.character.GameCharacter;
import group06.elevatorescape.location.Location;
import group06.elevatorescape.object.GameObject;

/**
 * Unit tests for World class.
 */
class WorldTest {

    private World world;
    private Location floor1;
    private Location floor2;
    private GameObject key;
    private GameObject map;
    private GameCharacter guard;

    @BeforeEach
    @SuppressWarnings("unused")
    void setup() {

        floor1 = new Location();
        floor1.setId(1);
        floor1.setLocation(1);
        floor1.setName("Floor 1");
        floor1.setDescription("Entrance");
        floor1.setImage("f1.png");

        floor2 = new Location();
        floor2.setId(2);
        floor2.setLocation(2);
        floor2.setName("Floor 2");
        floor2.setDescription("Upper area");
        floor2.setImage("f2.png");

        key = new GameObject(
                10, 1, "Key", true,
                null, 0, 0, "key.png", 10, null
        );

        map = new GameObject(
                11, 2, "Map", true,
                null, 0, 0, "map.png", 10, null
        );

        guard = new GameCharacter(
                1,
                1,
                "Guard",
                "A stern looking guard.",
                "I need a key.",
                List.of("Thanks."),
                List.of(10),
                null,
                0, 0,
                "",
                1
        );

        // Construct world with lists but without JSON loading
        world = new World(
                new ArrayList<>(List.of(floor1, floor2)),
                new ArrayList<>(List.of(key, map)),
                new ArrayList<>(List.of(guard))
        );
    }

    // ------------------------------------------------------------
    // getObject(int)
    // ------------------------------------------------------------
    @Test
    void getObject_existingId_returnsObject() {
        GameObject found = world.getObject(10);
        assertNotNull(found);
        assertEquals("Key", found.getName());
    }

    @Test
    void getObject_nonExistingId_returnsNull() {
        assertNull(world.getObject(999));
    }

    // ------------------------------------------------------------
    // getLocation(String)
    // ------------------------------------------------------------
    @Test
    void getLocation_existingName_returnsLocation() {
        Location l = world.getLocation("Floor 1");
        assertNotNull(l);
        assertEquals("Floor 1", l.getName());
    }

    @Test
    void getLocation_nonExistingName_returnsNull() {
        assertNull(world.getLocation("Penthouse"));
    }

    // ------------------------------------------------------------
    // Getters return actual lists
    // ------------------------------------------------------------
    @Test
    void getObjects_returnsUnderlyingList() {
        assertEquals(2, world.getObjects().size());
        assertTrue(world.getObjects().contains(key));
    }

    @Test
    void getLocations_returnsUnderlyingList() {
        assertEquals(2, world.getLocations().size());
        assertTrue(world.getLocations().contains(floor2));
    }

    @Test
    void getCharacters_returnsUnderlyingList() {
        assertEquals(1, world.getCharacters().size());
        assertTrue(world.getCharacters().contains(guard));
    }

    // ------------------------------------------------------------
    // getPlayer(): before loadWorld(), player is null
    // ------------------------------------------------------------
    @Test
    void getPlayer_beforeLoadWorld_isNull() {
        assertNull(world.getPlayer());
    }

    // Note: loadWorld() is intentionally NOT tested here because
    // it depends on actual JSON resources in /data/*.json,
    // which is outside a pure unit test scope.
}
