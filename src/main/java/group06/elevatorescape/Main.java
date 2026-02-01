/**
 * Elevator Escape - Main Application Class
 *
 * @file Main.java
 * @author Justin, Xuhua
 * @version 1.0
 */
package group06.elevatorescape;

import java.util.ArrayList;
import java.util.List;

import group06.elevatorescape.UI.FloorRegistry;
import group06.elevatorescape.UI.GameOverScreen;
import group06.elevatorescape.UI.GameUI;
import group06.elevatorescape.UI.GameWonScreen;
import group06.elevatorescape.UI.StartScreen;
import group06.elevatorescape.object.GameObject;
import group06.elevatorescape.player.Player;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

/**
 * Main application class for Elevator Escape game.
 */
public class Main extends Application {

    // Constants, game configuration
    private static final String APP_TITLE = "Elevator Escape";
    private static final int TURN_LIMIT = 40;
    private static final String WIN = "exit door";

    private World world;
    private TurnCounter turnCounter;
    private FloorRegistry floorRegistry;
    private Player player;
    private int currentFloor = 1;
    private Stage primaryStage;
    private String text = "";
    private boolean gameFinished = false;

    private GameUI.Callbacks gameCallbacks;

    /**
     * Initialize the start screen
     *
     * @param stage app window
     */
    @Override
    public void start(Stage stage) {

        this.primaryStage = stage;

        // show starting screen
        showStartScreen(stage);
        stage.setTitle(APP_TITLE);
        stage.show();
    }

    /**
     * Start a new game (reload everything directly from file to prevent state
     * carryover)
     */
    private void newGame() {
        this.turnCounter = new TurnCounter(TURN_LIMIT);
        this.gameFinished = false;
        this.currentFloor = 1;

        // create world data
        world = new World(
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>()
        );
        world.loadWorld();

        // get player from world
        player = world.getPlayer();

        floorRegistry = new FloorRegistry(world);
        floorRegistry.setUiRefresh(() -> refreshGameScene(text));
        floorRegistry.setMessageCallback(this::showMessage);

        // create callbacks
        gameCallbacks = new GameUI.Callbacks() {
            @Override
            public void onGotoFloor(int floor) {
                // -1 -> 0 because basement is floor -1 so index=0
                player.moveTo(world.getLocations().get((floor == -1) ? 0 : floor));
                System.out.println(player.getCurrentLocation().getName());
                currentFloor = floor;
                turnCounter.inc();
                refreshGameScene("Moved to " + (floor == -1 ? "Basement" : "floor " + floor) + ".");

                if (turnCounter.remaining() == 0) {
                    showGameOverScreen();
                }
            }

            @Override
            public Region createFloorPanel(int floor) {
                return floorRegistry.getViewForFloor(floor);
            }

            @Override
            public void onBack() {
                showStartScreen(primaryStage);
            }

            @Override
            public void onInventorySlotClicked(int slotIndex, GameObject item) {
                if (item == null) {
                    world.getPlayer().setCurrentObject(null);
                    text = ("This inventory slot is empty.");
                } else {
                    // set current object
                    player.setCurrentObject(item);
                    text = ("Selected: " + item.getName() + ".");
                }

                refreshGameScene(text);
            }

            @Override
            public List<GameObject> getInventoryItems() {
                // return the real inventory
                return player.getInventory().listItems();
            }
        };

        // trigger refresh after object/character clicks
        floorRegistry.setUiRefresh(() -> {
            turnCounter.inc();
            if (turnCounter.remaining() == 0) {
                showGameOverScreen();
            }

            refreshGameScene(text);
        });
    }

    /**
     * Start screen functions
     *
     * @param stage app window
     */
    private void showStartScreen(Stage stage) {
        Scene scene = StartScreen.create(
                1280, 720,
                () -> {
                    newGame();
                    showGameScreen(stage);
                },
                stage::close
        );
        stage.setScene(scene);
    }

    /**
     * Show the main game screen upon starting a new game
     *
     * @param stage app window
     */
    private void showGameScreen(@SuppressWarnings("unused") Stage stage) {
        // build / rebuild game scene
        refreshGameScene("");
    }

    /**
     * Show the game over screen
     *
     * This screen is shown when the player runs out of turns. Consistent style.
     */
    private void showGameOverScreen() {
        gameFinished = true;
        GameOverScreen.create(
                primaryStage,
                turnCounter,
                () -> {
                    showStartScreen(primaryStage);
                },
                TURN_LIMIT
        );
    }

    /**
     * Show the game won screen
     *
     * This screen is shown when the player wins the game. Consistent style.
     */
    private void showGameWonScreen() {
        gameFinished = true;
        GameWonScreen.create(
                primaryStage,
                turnCounter,
                () -> {
                    showStartScreen(primaryStage);
                },
                TURN_LIMIT
        );
    }

    /**
     * Refresh UI/rebuild game scene
     *
     * @param text message to show in the text area
     */
    private void refreshGameScene(String text) {
        if (gameFinished) {
            return;
        }
        Scene scene = GameUI.create(
                1280, 720,
                gameCallbacks, currentFloor, text, turnCounter.remaining()
        );
        primaryStage.setScene(scene);
    }

    /**
     * Helper to show a message on screen
     *
     * @param message the message to display
     */
    private void showMessage(String message) {
        if (message == null) {
            return;
        } else if (message.toLowerCase().contains("used") && message.toLowerCase().contains(WIN)) {
            showGameWonScreen();
            return;
        }
        text = message;
        refreshGameScene(text);
    }

    /**
     * Main function to run the application
     */
    public static void main(String[] args) {
        launch(args);
    }
}
