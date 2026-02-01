/**
 * Elevator Escape - GameObject Exception Unit Tests
 *
 * @file GameObjectExceptionTest.java
 * @author Xuhua
 * @version 1.0
 */
package group06.elevatorescape.object;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import group06.elevatorescape.World;
import group06.elevatorescape.location.Location;
import group06.elevatorescape.player.Player;

/**
 * Unit tests for GameObject exception handling
 */
public class GameObjectExceptionTest {

    /**
     * Helper: Create a minimal usable world with empty lists
     */
    private World emptyWorld() {
        return new World(
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>()
        );
    }

    /**
     * Helper: Minimal location for constructor
     */
    private Location dummyLoc() {
        Location loc = new Location();
        loc.setId(1);
        loc.setLocation(1);
        loc.setName("Floor 1");
        loc.setDescription("Test");
        loc.setImage("test.png");
        return loc;
    }

    /**
     * Helper: Minimal valid GameObject creation
     */
    private GameObject makeValid() {
        return new GameObject(
                1,
                1,
                "Gem",
                true,
                null,
                10,
                10,
                "gem.png",
                100,
                null
        );
    }

    // ----------------------------------------------------------
    // Constructor validation
    // ----------------------------------------------------------
    @Test
    void testConstructorThrowsOnNegativeId() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new GameObject(
                        -1, // invalid
                        1,
                        "Box",
                        true,
                        null,
                        0,
                        0,
                        "box.png",
                        100,
                        null
                )
        );

        assertEquals("id cannot be negative", ex.getMessage());
    }

    @Test
    void testConstructorThrowsOnNullName() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new GameObject(
                        1,
                        1,
                        null, // invalid
                        true,
                        null,
                        0,
                        0,
                        "box.png",
                        100,
                        null
                )
        );

        assertEquals("name cannot be null", ex.getMessage());
    }

    // ----------------------------------------------------------
    // Method validation — useBy()
    // ----------------------------------------------------------
    @Test
    void testUseByThrowsOnNullPlayer() {
        GameObject obj = makeValid();
        World world = emptyWorld();

        NullPointerException ex = assertThrows(
                NullPointerException.class,
                () -> obj.useBy(null, world)
        );

        assertEquals("player cannot be null", ex.getMessage());
    }

    @Test
    void testUseByThrowsIfPlayerStateInvalid() {

        // Required item object
        GameObject key = new GameObject(
                2,
                1,
                "Key",
                true,
                null,
                0,
                0,
                "key.png",
                10,
                null
        );

        // Door that requires the key
        GameObject door = new GameObject(
                3,
                1,
                "Door",
                false,
                2, // key id
                0,
                0,
                "door.png",
                10,
                null
        );

        // World must contain the key for world.getObject(id)
        World world = new World(
                new ArrayList<>(),
                new ArrayList<>(List.of(key)),
                new ArrayList<>()
        );

        // Create a player that throws from getCurrentObject()
        Player broken = new Player("Bob", dummyLoc(), new Inventory(), world) {
            @Override
            public GameObject getCurrentObject() {
                throw new IllegalStateException("player inventory corrupted");
            }
        };

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> door.useBy(broken, world)
        );

        assertEquals("player inventory corrupted", ex.getMessage());
    }
}
