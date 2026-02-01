/**
 * Elevator Escape - GameOverScreen Unit Tests
 *
 * @file GameOverScreenTest.java
 * @author Xuhua
 * @version 1.0
 */
package group06.elevatorescape.UI;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import group06.elevatorescape.TurnCounter;
import group06.elevatorescape.utils.FxRunnable;
import group06.elevatorescape.utils.SceneLookup;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

/**
 * Behavior tests for {@link GameOverScreen}.
 * <p>
 * These tests interact with JavaFX controls, so they must run on the FX
 * application thread.
 */
class GameOverScreenTest {

    private Stage stage;
    private final static int TEST_TURN_LIMIT = 10;

    @BeforeAll
    @SuppressWarnings("unused")
    static void initToolkit() throws Exception {
        FxRunnable.initToolkit();
    }

    @BeforeEach
    @SuppressWarnings("unused")
    void setUp() throws Exception {
        stage = FxRunnable.runOnFxThread(Stage::new);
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

    @Test
    void createWiresRestartButtonToResetCounterAndShowStart() throws Exception {
        TurnCounter counter = new TurnCounter(5);
        counter.inc();
        AtomicBoolean startCalled = new AtomicBoolean(false);

        Scene scene = FxRunnable.runOnFxThread(() -> GameOverScreen.create(
                stage,
                counter,
                () -> startCalled.set(true),
                TEST_TURN_LIMIT
        ));

        Button restart = SceneLookup.findButton(scene, "Restart");
        assertNotNull(restart, "Restart button should exist");

        FxRunnable.runOnFxThread(() -> {
            restart.fire();
            return null;
        });

        assertEquals(TEST_TURN_LIMIT, counter.remaining(), "Restart must reset to supplied turn limit");
        assertTrue(startCalled.get(), "Restart action should invoke start screen callback");
    }

    @Test
    void quitButtonClosesStage() throws Exception {
        Scene scene = FxRunnable.runOnFxThread(() -> GameOverScreen.create(
                stage,
                new TurnCounter(5),
                () -> {
                },
                5
        ));

        Button quit = SceneLookup.findButton(scene, "Quit"); // Find the button with text "Quit"
        assertNotNull(quit, "Quit button should exist");

        FxRunnable.runOnFxThread(() -> {
            quit.fire();
            return null;
        });

        assertFalse(stage.isShowing(), "Quit action should close the primary stage");
    }
}
