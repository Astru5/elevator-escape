/**
 * Elevator Escape - Inventory Unit Tests
 *
 * @file InventoryTest.java
 * @author Xuhua
 * @version 1.0
 */
package group06.elevatorescape.object;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for Inventory using the real GameObject constructor.
 */
class InventoryTest {

    private Inventory inventory;
    private GameObject key;
    private GameObject stone;
    private GameObject unpickableDoor;

    @BeforeEach
    @SuppressWarnings("unused")
    void setUp() {
        inventory = new Inventory();

        key = new GameObject(
                1,
                1,
                "Key",
                true,
                null,
                20,
                20,
                "key.png",
                100,
                null
        );

        stone = new GameObject(
                2,
                1,
                "Stone",
                true,
                null,
                0,
                0,
                "stone.png",
                100,
                null
        );

        unpickableDoor = new GameObject(
                3,
                1,
                "Door",
                false,
                null,
                100,
                100,
                "door.png",
                100,
                null
        );
    }

    // -------------------------------------------------------------
    // add()
    // -------------------------------------------------------------
    @Test
    void add_pickableItem_addsToInventory() {
        inventory.add(key);
        assertEquals(1, inventory.size());
        assertTrue(inventory.has(key));
    }

    @Test
    void add_unpickableItem_doesNotAdd() {
        inventory.add(unpickableDoor);
        assertEquals(0, inventory.size());
        assertFalse(inventory.has(unpickableDoor));
    }

    @Test
    void add_nullItem_throwsException() {
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> inventory.add(null));
        assertNotNull(thrown);
    }

    // -------------------------------------------------------------
    // remove()
    // -------------------------------------------------------------
    @Test
    void remove_existingItem_removesSuccessfully() {
        inventory.add(key);
        inventory.add(stone);

        inventory.remove(key);

        assertEquals(1, inventory.size());
        assertFalse(inventory.has(key));
        assertTrue(inventory.has(stone));
    }

    @Test
    void remove_nullItem_throwsException() {
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> inventory.remove(null));
        assertNotNull(thrown);
    }

    // -------------------------------------------------------------
    // getItemByName()
    // -------------------------------------------------------------
    @Test
    void getItemByName_existingItem_returnsItem() {
        inventory.add(key);

        GameObject found = inventory.getItemByName("Key");

        assertNotNull(found);
        assertEquals("Key", found.getName());
    }

    @Test
    void getItemByName_caseInsensitiveMatch_returnsItem() {
        inventory.add(key);

        GameObject found = inventory.getItemByName("kEy");

        assertNotNull(found);
        assertEquals("Key", found.getName());
    }

    @Test
    void getItemByName_unknownItem_returnsNull() {
        inventory.add(key);
        assertNull(inventory.getItemByName("Missing"));
    }

    @Test
    void getItemByName_nullName_throwsException() {
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> inventory.getItemByName(null));
        assertNotNull(thrown);
    }

    // -------------------------------------------------------------
    // has()
    // -------------------------------------------------------------
    @Test
    void has_itemWithMatchingName_returnsTrue() {
        inventory.add(key);

        // Same name, different id
        GameObject fakeKey = new GameObject(
                99,
                1,
                "Key",
                true,
                null,
                20,
                20,
                "key.png",
                100,
                null
        );

        assertTrue(inventory.has(fakeKey)); // name-based match
    }

    @Test
    void has_itemNotInInventory_returnsFalse() {
        inventory.add(key);
        assertFalse(inventory.has(stone));
    }

    @Test
    void has_nullItem_throwsException() {
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> inventory.has(null));
        assertNotNull(thrown);
    }

    // -------------------------------------------------------------
    // listItems() defensive copy
    // -------------------------------------------------------------
    @Test
    void listItems_returnsUnmodifiableList() {
        inventory.add(key);

        UnsupportedOperationException thrown = assertThrows(
                UnsupportedOperationException.class,
                () -> inventory.listItems().add(stone)
        );
        assertNotNull(thrown);
        assertTrue(inventory.listItems().contains(key));
        assertFalse(inventory.listItems().contains(stone));
    }
}
