/**
 * Elevator Escape - FloorRegistry Unit Tests
 *
 * @file FloorRegistryTest.java
 * @author Xuhua
 * @version 1.0
 */
package group06.elevatorescape.UI;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import group06.elevatorescape.World;
import group06.elevatorescape.character.GameCharacter;
import group06.elevatorescape.location.Location;
import group06.elevatorescape.object.GameObject;
import group06.elevatorescape.object.Inventory;
import group06.elevatorescape.player.Player;
import group06.elevatorescape.utils.FxRunnable;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Region;

/**
 * Unit tests for {@class FloorRegistry}. These tests instantiate JavaFX nodes
 * so they must run on the FX thread.
 */
class FloorRegistryTest {

    private TestWorld world;
    private Location floorOne;
    private FloorRegistry registry;

    @BeforeAll
    @SuppressWarnings("unused")
    static void initToolkit() throws Exception {
        FxRunnable.initToolkit();
    }

    @BeforeEach
    @SuppressWarnings("unused")
    void setUp() {
        world = new TestWorld();
        floorOne = new Location(10, 1, "Floor 1", "desc", null);
        world.registerLocation(floorOne);
        Player player = new Player("Tester", floorOne, new Inventory(), world);
        world.setPlayer(player);
        registry = new FloorRegistry(world);
    }

    @Test
    void clickingPickableObjectAddsItToInventoryAndRefreshesUi() throws Exception {
        GameObject key = new GameObject(
                1, 1, "Golden Key", true, null, 10, 10, "key.png", 64, new ArrayList<>()
        );
        floorOne.addObject(key);
        world.registerObject(key);

        List<String> messages = new ArrayList<>();
        AtomicBoolean refreshed = new AtomicBoolean(false);
        registry.setMessageCallback(messages::add);
        registry.setUiRefresh(() -> refreshed.set(true));

        Region region = FxRunnable.runOnFxThread(() -> registry.getViewForFloor(1));
        ImageView icon = FxRunnable.runOnFxThread(() -> findClickableImage(region));

        FxRunnable.runOnFxThread(() -> {
            firePrimaryClick(icon);
            return null;
        });

        assertEquals(1, world.getPlayer().getInventory().size(), "Player should pick up the item");
        assertEquals(List.of("Picked up: Golden Key"), messages, "UI should display pickup message");
        assertTrue(refreshed.get(), "UI refresh callback should run");
    }

    @Test
    void clickingNonPickableObjectDelegatesToUseBy() throws Exception {
        AtomicBoolean used = new AtomicBoolean(false);
        GameObject panel = new GameObject(
                3, 1, "Control Panel", false, null, 10, 10, "placeholder.png", 64, new ArrayList<>()
        ) {
            @Override
            public String useBy(Player player, World world) {
                used.set(true);
                return "Systems rebooted.";
            }
        };

        floorOne.addObject(panel);
        world.registerObject(panel);

        List<String> messages = new ArrayList<>();
        AtomicBoolean refreshed = new AtomicBoolean(false);
        registry.setMessageCallback(messages::add);
        registry.setUiRefresh(() -> refreshed.set(true));

        Region region = FxRunnable.runOnFxThread(() -> registry.getViewForFloor(1));
        ImageView icon = FxRunnable.runOnFxThread(() -> findClickableImage(region));

        FxRunnable.runOnFxThread(() -> {
            firePrimaryClick(icon);
            return null;
        });

        assertTrue(used.get(), "`useBy` should be invoked for non-pickable objects");
        assertEquals(List.of("Systems rebooted."), messages, "Message callback should relay object response");
        assertTrue(refreshed.get(), "UI refresh should run after object interaction");
    }

    @Test
    void clickingCharacterPassesInteractionMessageThrough() throws Exception {
        TrackingPlayer player = new TrackingPlayer(floorOne, world);
        world.setPlayer(player);

        GameCharacter npc = new GameCharacter();
        npc.setName("Caretaker");
        npc.setDescription("Helpful NPC");
        npc.setImage("electrician.png");
        npc.setSize(64);
        npc.setX(20);
        npc.setY(30);
        floorOne.addCharacter(npc);

        List<String> messages = new ArrayList<>();
        AtomicBoolean refreshed = new AtomicBoolean(false);
        registry.setMessageCallback(messages::add);
        registry.setUiRefresh(() -> refreshed.set(true));

        Region region = FxRunnable.runOnFxThread(() -> registry.getViewForFloor(1));
        ImageView icon = FxRunnable.runOnFxThread(() -> findClickableImage(region));

        FxRunnable.runOnFxThread(() -> {
            firePrimaryClick(icon);
            return null;
        });

        assertEquals("Caretaker", player.getLastInteractionTarget(), "Player should interact with the clicked character");
        assertEquals(List.of("Greetings Caretaker"), messages, "Character message should propagate to UI");
        assertTrue(refreshed.get(), "UI refresh should occur after character interaction");
    }

    private static ImageView findClickableImage(Region region) {
        AnchorPane pane = (AnchorPane) region;
        for (Node node : pane.getChildren()) {
            if (node instanceof ImageView image && image.getOnMouseClicked() != null) {
                return image;
            }
        }
        throw new AssertionError("No clickable image view found");
    }

    private static void firePrimaryClick(Node node) {
        MouseEvent event = new MouseEvent(
                MouseEvent.MOUSE_CLICKED,
                0, 0, 0, 0,
                MouseButton.PRIMARY,
                1,
                false, false, false, false,
                true, false, false,
                true, false, false,
                null
        );
        node.fireEvent(event);
    }

    /**
     * Lightweight World stub that lets the tests plug in hand-crafted
     * locations, objects, and player instances without loading JSON assets.
     */
    private static final class TestWorld extends World {

        private final Map<String, Location> locations = new HashMap<>();
        private final Map<Integer, GameObject> objects = new HashMap<>();
        private Player player;

        TestWorld() {
            super(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        }

        void setPlayer(Player player) {
            this.player = player;
        }

        void registerLocation(Location location) {
            locations.put(location.getName(), location);
        }

        void registerObject(GameObject object) {
            objects.put(object.getId(), object);
        }

        @Override
        public Location getLocation(String name) {
            return locations.get(name);
        }

        @Override
        public Player getPlayer() {
            return player;
        }

        @Override
        public GameObject getObject(int id) {
            GameObject obj = objects.get(id);
            return (obj != null) ? obj : super.getObject(id);
        }
    }

    /**
     * Player stub that records the last character it interacted with so tests
     * can assert the correct handler path was exercised.
     */
    private static final class TrackingPlayer extends Player {

        private String lastInteractionTarget;

        TrackingPlayer(Location location, World world) {
            super("Player", location, new Inventory(), world);
        }

        @Override
        public String interact(GameCharacter target) {
            this.lastInteractionTarget = (target == null) ? null : target.getName();
            return (target == null) ? null : "Greetings " + target.getName();
        }

        String getLastInteractionTarget() {
            return lastInteractionTarget;
        }
    }
}
