/**
 * Elevator Escape - Location Unit Tests
 *
 * @file LocationTest.java
 * @author Xuhua
 * @version 1.0
 */
package group06.elevatorescape.location;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import group06.elevatorescape.character.GameCharacter;
import group06.elevatorescape.object.GameObject;

/**
 * Unit tests for Location class
 */
public class LocationTest {

    private Location loc;

    @BeforeEach
    @SuppressWarnings("unused")
    void setup() {
        loc = new Location();
        loc.setId(1);
        loc.setLocation(2);
        loc.setName("Hallway");
        loc.setDescription("A quiet hallway.");
        loc.setImage("hall.png");
    }

    // ------------------------------------------------------------
    // Constructor tests
    // ------------------------------------------------------------
    @Test
    void constructor_setsFieldsCorrectly() {
        Location l = new Location(10, 3, "Basement", "Cold room", "basement.jpg");

        assertEquals(10, l.getId());
        assertEquals(3, l.getFloor());
        assertEquals("Basement", l.getName());
        assertEquals("Cold room", l.getDescription());
        assertEquals("basement.jpg", l.getImagePath());
    }

    @Test
    void defaultConstructor_initializesEmptyLists() {
        Location l = new Location();
        assertTrue(l.getObjects().isEmpty());
        assertTrue(l.getCharacters().isEmpty());
    }

    // ------------------------------------------------------------
    // Getter/setter tests
    // ------------------------------------------------------------
    @Test
    void setters_updateFieldsCorrectly() {
        loc.setId(5);
        loc.setLocation(9);
        loc.setName("Lobby");
        loc.setDescription("Bright lobby");
        loc.setImage("lobby.png");

        assertEquals(5, loc.getId());
        assertEquals(9, loc.getFloor());
        assertEquals("Lobby", loc.getName());
        assertEquals("Bright lobby", loc.getDescription());
        assertEquals("lobby.png", loc.getImagePath());
    }

    // ------------------------------------------------------------
    // Object list management
    // ------------------------------------------------------------
    @Test
    void addObject_objectAppearsInList() {
        GameObject obj = new GameObject(
                1, 2, "Key", true,
                null, 0, 0,
                "key.png", 1, null
        );

        loc.addObject(obj);

        List<GameObject> objects = loc.getObjects();

        assertEquals(1, objects.size());
        assertEquals(obj, objects.get(0));
    }

    @Test
    void removeObject_objectIsRemoved() {
        GameObject key = new GameObject(
                1, 2, "Key", true,
                null, 0, 0,
                "key.png", 1, null
        );

        GameObject map = new GameObject(
                2, 2, "Map", true,
                null, 0, 0,
                "map.png", 1, null
        );

        loc.addObject(key);
        loc.addObject(map);

        loc.removeObject(key);

        List<GameObject> objs = loc.getObjects();

        assertEquals(1, objs.size());
        assertEquals(map, objs.get(0));
    }

    @Test
    void getObjects_returnsDefensiveCopy() {
        GameObject obj = new GameObject(
                1, 2, "Coin", true,
                null, 0, 0,
                "coin.png", 1, null
        );

        loc.addObject(obj);

        List<GameObject> list = loc.getObjects();
        list.clear(); // modify external list

        // internal list must remain intact
        assertEquals(1, loc.getObjects().size());
    }

    // ------------------------------------------------------------
    // Character list management
    // ------------------------------------------------------------
    @Test
    void addCharacter_characterAppearsInList() {
        GameCharacter c = new GameCharacter(
                10, 2, "Bob", "Guard", "Need key",
                List.of("Thanks"), List.of(1),
                null, 0, 0, "", 1
        );

        loc.addCharacter(c);

        List<GameCharacter> chars = loc.getCharacters();
        assertEquals(1, chars.size());
        assertEquals(c, chars.get(0));
    }

    @Test
    void getCharacters_returnsDefensiveCopy() {
        GameCharacter c = new GameCharacter(
                10, 2, "Bob", "Guard", "Need key",
                List.of("Thanks"), List.of(1),
                null, 0, 0, "", 1
        );

        loc.addCharacter(c);

        List<GameCharacter> list = loc.getCharacters();
        list.clear(); // modify external list

        assertEquals(1, loc.getCharacters().size());
    }

    // ------------------------------------------------------------
    // Additional behavior
    // ------------------------------------------------------------
    @Test
    void describe_returnsDescription() {
        assertEquals("A quiet hallway.", loc.describe());
    }
}
