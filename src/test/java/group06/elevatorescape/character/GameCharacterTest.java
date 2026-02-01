/**
 * Elevator Escape - GameCharacter Unit Tests
 *
 * @file GameCharacterTest.java
 * @author Xuhua
 * @version 1.0
 */
package group06.elevatorescape.character;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import group06.elevatorescape.World;
import group06.elevatorescape.location.Location;
import group06.elevatorescape.object.GameObject;
import group06.elevatorescape.object.Inventory;
import group06.elevatorescape.player.Player;

/**
 * Unit tests for GameCharacter using real World, Player, and GameObject.
 */
public class GameCharacterTest {

    private World world;
    private Player player;
    private Location loc;

    @BeforeEach
    @SuppressWarnings("unused")
    void setup() {

        List<Location> locs = new ArrayList<>();
        List<GameObject> objs = new ArrayList<>();
        List<GameCharacter> chars = new ArrayList<>();

        world = new World(locs, objs, chars);

        // Construct a real location
        loc = new Location();
        loc.setId(1);
        loc.setLocation(1);
        loc.setName("Floor 1");
        loc.setDescription("Test Floor");
        loc.setImage("img");

        locs.add(loc);

        // Build player
        player = new Player("Tester", loc, new Inventory(), world);
    }

    private GameObject makeObject(int id, String name) {
        GameObject o = new GameObject(
                id, 1, name, true,
                null, 0, 0,
                "", 1, null);
        world.getObjects().add(o);
        loc.addObject(o);
        return o;
    }

    private GameCharacter makeCharacter(
            int id,
            List<Integer> wanted,
            Integer gives,
            String needPhrase,
            List<String> thankPhrases) {
        GameCharacter c = new GameCharacter(
                id,
                1,
                "Bob",
                "NPC",
                needPhrase,
                thankPhrases,
                wanted,
                gives,
                0, 0,
                "",
                1);
        world.getCharacters().add(c);
        return c;
    }

    // ---------------------------------------------------------
    // Constructor validation & defensive copying
    // ---------------------------------------------------------
    @Test
    void constructor_copiesListsDefensively() {
        List<String> phrases = new ArrayList<>(List.of("hello"));
        List<Integer> wanted = new ArrayList<>(List.of(10));

        GameCharacter c = makeCharacter(
                1,
                wanted,
                null,
                "I need help",
                phrases);

        wanted.add(999);
        phrases.add("mutated");

        // internal lists must not change
        assertEquals(1, c.getWantedItems().size());
        assertEquals(10, c.getWantedItems().get(0));
    }

    @Test
    void constructor_throwsIfNameNull() {
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> new GameCharacter(
                1, 1,
                null,
                "desc",
                "need",
                List.of("a"),
                List.of(1),
                1,
                0, 0,
                "",
                1));
        assertEquals("name cannot be null", thrown.getMessage());
    }

    @Test
    void constructor_throwsIfDescriptionNull() {
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> new GameCharacter(
                1, 1,
                "Bob",
                null,
                "need",
                List.of("a"),
                List.of(1),
                1,
                0, 0,
                "",
                1));
        assertEquals("description cannot be null", thrown.getMessage());
    }

    // ---------------------------------------------------------
    // speak(): needPhrase + empty thankPhrases
    // ---------------------------------------------------------
    @Test
    void speak_needPhraseButNoThankPhrases() {
        GameCharacter c = makeCharacter(
                1,
                List.of(), // wanted irrelevant for speak()
                null,
                "Help me!",
                new ArrayList<>() // empty thank list
        );

        assertEquals("Bob has nothing to say.", c.speak());
    }

    // ---------------------------------------------------------
    // speak(): needPhrase exists → speak needPhrase
    // ---------------------------------------------------------
    @Test
    void speak_needPhrasePresent() {
        GameCharacter c = makeCharacter(
                1,
                List.of(),
                null,
                "Bring me apples",
                List.of("unused"));

        assertEquals("Bob says: Bring me apples", c.speak());
    }

    // ---------------------------------------------------------
    // speak(): needPhrase null → speak random thank phrase
    // ---------------------------------------------------------
    @Test
    void speak_randomThankPhrase() {
        List<String> thanks = List.of("Thanks!", "Cheers!");

        GameCharacter c = makeCharacter(
                1,
                List.of(),
                null,
                null, // no need phrase
                thanks);

        String out = c.speak();
        assertTrue(
                out.equals("Bob says: Thanks!")
                || out.equals("Bob says: Cheers!"));
    }

    // ---------------------------------------------------------
    // interact(): player holds nothing → speak + wanted hint
    // ---------------------------------------------------------
    @Test
    void interact_noItemHeld_showsWantedHint() {

        GameObject apple = makeObject(10, "Apple");
        GameCharacter bob = makeCharacter(
                1,
                List.of(10),
                null,
                "I need something",
                List.of("ok"));

        player.setCurrentObject(null);

        String result = bob.interact(player, world);

        assertTrue(result.contains("Bob says: I need something"));
        assertTrue(result.contains("Bob seems to be looking for: Apple"));
    }

    // ---------------------------------------------------------
    // interact(): wrong item held → speak + wanted hint
    // ---------------------------------------------------------
    @Test
    void interact_wrongItemHeld() {

        GameObject apple = makeObject(10, "Apple");
        assert (apple.getName().equals("Apple"));

        GameObject stick = makeObject(99, "Stick");
        assert (stick.getName().equals("Stick"));

        GameCharacter bob = makeCharacter(
                1,
                List.of(10),
                null,
                "I need something",
                List.of("ok"));

        player.setCurrentObject(stick);

        String result = bob.interact(player, world);

        assertTrue(result.contains("Bob seems to be looking for: Apple"));
    }

    // ---------------------------------------------------------
    // interact(): correct item held but character still wants more items
    // ---------------------------------------------------------
    @Test
    void interact_correctItemHeld_notFinalItem() {

        GameObject apple = makeObject(10, "Apple");
        GameObject banana = makeObject(20, "Banana");
        GameObject reward = makeObject(99, "Key");

        // wants apple AND banana
        GameCharacter bob = makeCharacter(
                1,
                new ArrayList<>(List.of(10, 20)),
                99, // reward ID
                "help",
                List.of("ok"));

        // simulate holding apple
        player.getInventory().add(apple);
        player.setCurrentObject(apple);

        String result = bob.interact(player, world);

        assertEquals("You gave Apple to Bob.", result);

        // apple removed from wanted
        assertEquals(List.of(20), bob.getWantedItems());

        assertFalse(player.getInventory().has(apple));

        assertTrue(bob.speak().contains("help"));
    }

    // ------------------------------------------------------------
    // interact(): correct final item held → character gives reward
    // ------------------------------------------------------------
    @Test
    void interact_correctFinalItemHeld_receivesReward() {

        GameObject apple = makeObject(10, "Apple");
        GameObject reward = makeObject(99, "Golden Key");

        GameCharacter bob = makeCharacter(
                1,
                new ArrayList<>(List.of(10)), // one wanted item
                99, // reward ID
                "Bring me food",
                List.of("ok"));

        player.getInventory().add(apple);
        player.setCurrentObject(apple);

        String result = bob.interact(player, world);

        assertTrue(result.contains("He gives you Golden Key."));

        // reward added to inventory
        assertTrue(player.getInventory().has(reward));

        // apple removed
        assertFalse(player.getInventory().has(apple));

        // wanted list empty
        assertTrue(bob.getWantedItems().isEmpty());
    }

    // ---------------------------------------------------------
    // isWanted() verification
    // ---------------------------------------------------------
    @Test
    void isWanted_returnsTrueIfItemMatches() {
        GameObject apple = makeObject(10, "Apple");
        GameCharacter bob = makeCharacter(
                1,
                List.of(10),
                null,
                "need",
                List.of("ok"));

        bob.setWanted(List.of(10));

        assertTrue(bob.isWanted(apple));
    }

    @Test
    void isWanted_returnsFalseIfNotWanted() {
        GameObject apple = makeObject(10, "Apple");
        GameCharacter bob = makeCharacter(
                1,
                List.of(20),
                null,
                "need",
                List.of("ok"));

        assertFalse(bob.isWanted(apple));
    }
}
