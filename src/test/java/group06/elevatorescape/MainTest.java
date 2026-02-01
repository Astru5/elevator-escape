/**
 * Elevator Escape - Main Unit Tests
 *
 * @file MainTest.java
 * @author Xuhua
 * @version 1.0
 */
package group06.elevatorescape;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import group06.elevatorescape.UI.GameUI;
import group06.elevatorescape.object.GameObject;
import group06.elevatorescape.player.Player;
import group06.elevatorescape.utils.FxRunnable;
import javafx.stage.Stage;

/**
 * Unit tests for {@link Main}. These tests boot a minimal JavaFX runtime so we
 * can exercise the controller logic without launching the full application.
 */
class MainTest {

    private Main main;
    private Stage stage;

    @BeforeAll
    @SuppressWarnings("unused")
    static void initToolkit() throws Exception {
        FxRunnable.initToolkit();
    }

    @BeforeEach
    @SuppressWarnings("unused")
    void setUp() throws Exception {
        main = new Main();
        stage = FxRunnable.runOnFxThread(Stage::new);
        setField("primaryStage", stage);
    }

    @AfterEach
    @SuppressWarnings("unused")
    void tearDown() throws Exception {
        if (stage != null) {
            FxRunnable.runOnFxThread(() -> {
                stage.close();
                return null;
            });
        }
    }

    /**
     * Sanity-check that the JavaFX lifecycle hooks wire the start screen to the
     * primary stage with the expected title so the app window renders
     * correctly.
     */
    @Test
    void startSetsWindowTitleAndScene() throws Exception {
        FxRunnable.runOnFxThread(() -> {
            main.start(stage);
            return null;
        });

        FxRunnable.runOnFxThread(() -> {
            assertEquals("Elevator Escape", stage.getTitle());
            assertNotNull(stage.getScene(), "Start screen scene should be attached");
            assertTrue(stage.isShowing(), "Stage should be visible after start");
            return null;
        });
    }

    /**
     * Ensure the internal `newGame()` bootstrap method reinstantiates every
     * game subsystem so each run starts from a clean state.
     */
    @Test
    void newGameInitializesWorldAndTurnCounter() throws Exception {
        invokeNewGame();

        // World and player references should be freshly created and consistent.
        World world = (World) getField("world");
        assertNotNull(world, "World should be created");

        Player player = (Player) getField("player");
        assertNotNull(player, "Player should exist");
        assertSame(player, world.getPlayer(), "Player reference should match world's player");

        // Turn counter must reset to the configured limit.
        TurnCounter turnCounter = (TurnCounter) getField("turnCounter");
        assertNotNull(turnCounter, "Turn counter should exist");
        assertEquals(40, turnCounter.remaining(), "Turn limit should reset to default");

        // UI plumbing needs to be in place so callbacks function when the scene loads.
        assertNotNull(getField("floorRegistry"), "Floor registry must be available");
        assertNotNull(getField("gameCallbacks"), "Game callbacks should be registered");
    }

    /**
     * Verify the inventory callback wiring updates both the player's selected
     * object and the UI message when slots are clicked.
     */
    @Test
    void inventorySelectionUpdatesCurrentObjectAndFeedbackText() throws Exception {
        invokeNewGame();
        GameUI.Callbacks callbacks = (GameUI.Callbacks) getField("gameCallbacks");
        Player player = (Player) getField("player");
        GameObject key = new GameObject(
                99, 1, "Master Key", true, null, 0, 0, null, 1, new ArrayList<>()
        );

        // Selecting a non-empty slot should set the current object and note the selection.
        FxRunnable.runOnFxThread(() -> {
            callbacks.onInventorySlotClicked(0, key);
            return null;
        });

        assertSame(key, player.getCurrentObject(), "Selected item should become player's current object");
        assertEquals("Selected: Master Key.", getField("text"), "Feedback text should describe the selection");

        // Clicking an empty slot should clear the current item and show the fallback text.
        FxRunnable.runOnFxThread(() -> {
            callbacks.onInventorySlotClicked(1, null);
            return null;
        });

        assertNull(player.getCurrentObject(), "Clearing an empty slot should reset current object");
        assertEquals(
                "This inventory slot is empty.",
                getField("text"),
                "Feedback text should explain empty slots"
        );
    }

    private void invokeNewGame() throws Exception {
        Method newGame = Main.class.getDeclaredMethod("newGame");
        newGame.setAccessible(true);
        newGame.invoke(main);
    }

    private Object getField(String name) throws Exception {
        Field field = Main.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(main);
    }

    private void setField(String name, Object value) throws Exception {
        Field field = Main.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(main, value);
    }
}
