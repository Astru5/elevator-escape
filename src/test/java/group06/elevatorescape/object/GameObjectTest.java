/**
 * Elevator Escape - GameObject Unit Tests
 *
 * @file GameObjectTest.java
 * @author Xuhua
 * @version 1.0
 */
package group06.elevatorescape.object;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import group06.elevatorescape.World;
import group06.elevatorescape.character.GameCharacter;
import group06.elevatorescape.location.Location;
import group06.elevatorescape.player.Player;

/**
 * Unit tests for GameObject using the real World + real Player + real Location
 * implementations.
 */
public class GameObjectTest {

    private Player player;
    private World world;
    private Location floor1;

    @BeforeEach
    @SuppressWarnings("unused")
    void setup() {

        List<Location> locs = new ArrayList<>();
        List<GameObject> objs = new ArrayList<>();
        List<GameCharacter> chars = new ArrayList<>();

        world = new World(locs, objs, chars);

        // Use the default constructor and set fields manually
        floor1 = new Location();
        floor1.setId(1);
        floor1.setLocation(1);
        floor1.setName("Floor 1");
        floor1.setDescription("Test Floor");
        floor1.setImage("test.png");

        locs.add(floor1);

        player = new Player("Tester", floor1, new Inventory(), world);
    }

    /**
     * helper to create and place object in world
     */
    private GameObject make(int id, Integer requiredItem, ArrayList<Integer> gives) {
        GameObject o = new GameObject(
                id,
                1,
                "Door",
                false,
                requiredItem,
                10,
                20,
                "/img.png",
                40,
                gives
        );

        world.getObjects().add(o);
        floor1.addObject(o);

        return o;
    }

    // ---------------------------------------------------------
    // Constructor validation
    // ---------------------------------------------------------
    @Test
    void constructor_throwsIfIdNegative() {
        assertThrows(IllegalArgumentException.class, ()
                -> new GameObject(-1, 1, "X", false, null, 0, 0, "", 1, null));
    }

    @Test
    void constructor_throwsIfNameNull() {
        assertThrows(IllegalArgumentException.class, ()
                -> new GameObject(99, 1, null, false, null, 0, 0, "", 1, null));
    }

    @Test
    void constructor_setsAllFields() {
        ArrayList<Integer> gives = new ArrayList<>();
        gives.add(15);

        GameObject o = new GameObject(
                10,
                -1,
                "Box",
                true,
                7,
                8,
                9,
                "box.png",
                42,
                gives
        );

        assertEquals(10, o.getId());
        assertEquals(-1, o.getLocation());
        assertEquals("Box", o.getName());
        assertTrue(o.isPickable());
        assertEquals(7, o.getRequiredItem());
        assertEquals(8, o.getX());
        assertEquals(9, o.getY());
        assertEquals("box.png", o.getImagePath());
        assertEquals(42, o.getSize());
    }

    // ---------------------------------------------------------
    // useBy() behavior
    // ---------------------------------------------------------
    @Test
    void useBy_throwsIfPlayerNull() {
        GameObject obj = make(1, null, null);
        assertThrows(NullPointerException.class, () -> obj.useBy(null, world));
    }

    @Test
    void useBy_noRequiredItem_returnsDefaultEffect() {
        GameObject obj = make(1, null, null);
        assertEquals("Nothing happens.", obj.useBy(player, world));
    }

    // ---------------------------------------------------------
    // Required item missing
    // ---------------------------------------------------------
    @Test
    void useBy_returnsNeedMessageIfPlayerDoesNotHaveRequired() {

        int reqId = 20;

        GameObject req = new GameObject(
                reqId,
                1,
                "Master Key",
                true,
                null,
                0, 0,
                "master.png",
                1,
                null
        );

        world.getObjects().add(req);
        floor1.addObject(req);

        GameObject door = make(1, reqId, null);

        player.setCurrentObject(null);

        String msg = door.useBy(player, world);

        assertEquals("You need Master Key to use the Door.", msg);
    }

    // ---------------------------------------------------------
    // Required item matches, no gives
    // ---------------------------------------------------------
    @Test
    void useBy_requiredItemMatches_noGives() {

        int reqId = 5;

        GameObject key = new GameObject(
                reqId,
                1,
                "Key",
                true,
                null,
                0, 0,
                "",
                1,
                null
        );

        world.getObjects().add(key);
        floor1.addObject(key);

        GameObject door = make(200, reqId, null);

        // Player must hold the key in inventory to allow Player.use()
        player.getInventory().add(key);
        player.setCurrentObject(key);

        String msg = door.useBy(player, world);

        assertEquals("You used Key on Door.", msg);
        assertNull(door.getRequiredItem());

        // key is removed from inventory by Player.use()
        assertFalse(player.getInventory().has(key));
    }

    // ---------------------------------------------------------
    // Required item matches, gives items
    // ---------------------------------------------------------
    @Test
    void useBy_requiredItemMatches_withGives() {

        int reqId = 8;

        GameObject tool = new GameObject(
                reqId,
                1,
                "Wrench",
                true,
                null,
                0, 0,
                "",
                1,
                null
        );
        world.getObjects().add(tool);
        floor1.addObject(tool);

        GameObject apple = new GameObject(10, 1, "Apple", true, null, 0, 0, "", 1, null);
        GameObject gem = new GameObject(11, 1, "Gem", true, null, 0, 0, "", 1, null);

        world.getObjects().add(apple);
        world.getObjects().add(gem);
        floor1.addObject(apple);
        floor1.addObject(gem);

        ArrayList<Integer> gives = new ArrayList<>();
        gives.add(10);
        gives.add(11);

        GameObject machine = make(300, reqId, gives);

        player.getInventory().add(tool);
        player.setCurrentObject(tool);

        String msg = machine.useBy(player, world);

        assertEquals("You used Wrench on Door and received Apple Gem .", msg);

        assertTrue(gives.isEmpty());
        assertNull(machine.getRequiredItem());

        assertTrue(player.getInventory().has(apple));
        assertTrue(player.getInventory().has(gem));

        // tool should be removed after player.use()
        assertFalse(player.getInventory().has(tool));
    }
}
