/**
 * Elevator Escape - GameWonScreen Unit Tests
 *
 * @file GameWonScreenTest.java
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
import javafx.scene.control.Label;
import javafx.stage.Stage;

/**
 * Behavior tests for {@link GameWonScreen}.
 */
class GameWonScreenTest {

    private static final int TURN_LIMIT = 40;

    private Stage stage;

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
    void statsLabelReflectsTurnCount() throws Exception {
        TurnCounter counter = new TurnCounter(TURN_LIMIT);
        counter.inc();
        counter.inc();

        Scene scene = FxRunnable.runOnFxThread(() -> GameWonScreen.create(
                stage,
                counter,
                () -> {
                },
                TURN_LIMIT
        ));

        String expected = "Turns used: " + counter.getTurnCount();
        Label stats = SceneLookup.findLabel(scene, expected);

        assertNotNull(stats, "Stats label should display turns used");
        assertEquals(expected, stats.getText());
    }

    @Test
    void homeButtonResetsCounterAndShowsStart() throws Exception {
        TurnCounter counter = new TurnCounter(TURN_LIMIT);
        counter.inc();
        AtomicBoolean startCalled = new AtomicBoolean(false);

        Scene scene = FxRunnable.runOnFxThread(() -> GameWonScreen.create(
                stage,
                counter,
                () -> startCalled.set(true),
                TURN_LIMIT
        ));

        Button home = SceneLookup.findButton(scene, "Home");
        assertNotNull(home, "Home button should exist");

        FxRunnable.runOnFxThread(() -> {
            home.fire();
            return null;
        });

        assertEquals(TURN_LIMIT, counter.remaining(), "Home action should reset turn counter");
        assertTrue(startCalled.get(), "Home action should navigate to start screen");
    }

    @Test
    void quitButtonClosesStage() throws Exception {
        Scene scene = FxRunnable.runOnFxThread(() -> GameWonScreen.create(
                stage,
                new TurnCounter(TURN_LIMIT),
                () -> {
                },
                TURN_LIMIT
        ));

        Button quit = SceneLookup.findButton(scene, "Quit");
        assertNotNull(quit, "Quit button should exist");

        FxRunnable.runOnFxThread(() -> {
            quit.fire();
            return null;
        });

        assertFalse(stage.isShowing(), "Quit should close the stage");
    }
}
