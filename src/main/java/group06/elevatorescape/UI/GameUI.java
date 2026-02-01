/**
 * Elevator Escape - GameUI class
 *
 * @file GameUI.java
 * @author Justin, Xuhua, Yu
 * @version 1.0
 */
package group06.elevatorescape.UI;

import java.util.ArrayList;
import java.util.List;

import group06.elevatorescape.object.GameObject;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * GameUI class for Elevator Escape game.
 */
public class GameUI {

    // base dimensions
    private static final double BASE_W = 1920;
    private static final double BASE_H = 1080;

    // padding and sizes
    private static final double BASE_OUTER_PAD = 15;
    private static final double BASE_GAP = 30;
    private static final double BASE_TOPBAR_H = 100;
    private static final double BASE_RIGHT_W = 250;
    private static final double BASE_INV_H = 115;
    private static final double BASE_SLOT_SIZE = 100;
    private static final double BASE_SLOT_GAP = 22;
    private static final double KEY_W = 100;
    private static final double KEY_H = 100;

    // Right column section ratios
    private static final double RIGHT_TOP = 0.20;
    private static final double RIGHT_MID = 0.50;
    private static final double RIGHT_BOT = 0.30;

    /**
     * Callbacks interface for GameUI interactions.
     */
    public interface Callbacks {

        // the onGotoFloor callback is mainly for testing to print in console
        void onGotoFloor(int floor);

        // load the floor panel when requested
        Region createFloorPanel(int floor);

        // back to start screen
        void onBack();

        // inventory
        java.util.List<GameObject> getInventoryItems();

        // when an inventory slot is clicked
        void onInventorySlotClicked(int slotIndex, GameObject item);
    }

    /**
     * Create a default game scene for testing
     *
     * @param w width of the scene
     * @param h height of the scene
     * @return the created Scene
     */
    public static Scene create(int w, int h) {
        return create(w, h, new Callbacks() {
            @Override
            public void onGotoFloor(int floor) {
            }

            @Override
            public Region createFloorPanel(int floor) {
                VBox box = new VBox(10);
                box.setAlignment(Pos.CENTER);
                box.getChildren().add(new Label("Floor " + floor));
                return box;
            }

            @Override
            public void onBack() {
            }

            @Override
            public java.util.List<GameObject> getInventoryItems() {
                return new ArrayList<>();
            }

            @Override
            public void onInventorySlotClicked(int slotIndex, GameObject item) {
            }

        }, 1, "", 40);
    }

    /**
     * Create the main game scene
     *
     * @param w width of the scene
     * @param h height of the scene
     * @param cb callbacks for UI interactions
     * @param floor current floor
     * @param displayText text to display
     * @param turnsLeft number of turns left
     * @return the created Scene
     */
    public static Scene create(int w, int h,
            Callbacks cb, int floor, String displayText, int turnsLeft) {
        // Root
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color:#1E1E1E;");

        // create top bar
        HBox topbar = new HBox();
        topbar.setAlignment(Pos.CENTER_LEFT);
        topbar.setSpacing(20);
        topbar.getStyleClass().add("topbar");

        Button back = new Button("Exit Game");
        back.getStyleClass().add("back");
        back.setOnAction(e -> cb.onBack());

        Label title = new Label("Elevator Escape");
        title.getStyleClass().add("title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label turns = new Label("Turns Left: " + turnsLeft);
        turns.getStyleClass().add("turns");

        topbar.getChildren().addAll(back, title, spacer, turns);
        StackPane topFramed = frame(topbar);
        root.setTop(topFramed);

        // split into left and right columns (game and keypad)
        GridPane center = new GridPane();
        root.setCenter(center);

        ColumnConstraints cLeft = new ColumnConstraints();
        cLeft.setHgrow(Priority.ALWAYS);

        ColumnConstraints cRight = new ColumnConstraints();
        cRight.setHgrow(Priority.NEVER);
        center.getColumnConstraints().addAll(cLeft, cRight);

        // actual game area
        StackPane gameArea = new StackPane();
        gameArea.getStyleClass().add("panel");
        Canvas canvas = new Canvas(10, 10);
        gameArea.getChildren().add(canvas);

        // intialize first floor
        Region initialFloor = cb.createFloorPanel(floor);
        if (initialFloor != null) {
            gameArea.getChildren().add(initialFloor);
        }

        StackPane gameFramed = frame(gameArea);
        center.add(gameFramed, 0, 0);

        // right side
        VBox right = new VBox();

        // elevator stuff
        StackPane elevDispWrap = new StackPane();
        elevDispWrap.getStyleClass().add("panel");
        VBox elevDisp = new VBox();
        elevDisp.getStyleClass().add("elev-display");
        Label cap = new Label("Current Floor:");
        cap.getStyleClass().add("elev-caption");
        Label digit = new Label(floor == 1 ? "G" : (floor == -1 ? "B" : String.valueOf(floor)));
        digit.getStyleClass().add("elev-digit");
        elevDisp.getChildren().addAll(cap, digit);
        elevDispWrap.getChildren().add(elevDisp);

        // keypad layout
        GridPane keypad = new GridPane();
        List<Button> keypadButtons = new ArrayList<>();
        String[][] labels = {
            {"8", "9"},
            {"6", "7"},
            {"4", "5"},
            {"2", "3"},
            {"B", "G"},};

        // small panel on bottom right for text
        StackPane actions = new StackPane();
        actions.getStyleClass().add("panel");

        // label that shows the text
        Label actionsLabel = new Label(displayText);
        actionsLabel.getStyleClass().add("actions-text");
        actionsLabel.setWrapText(true);
        actions.getChildren().add(actionsLabel);

        // create the buttons and make them actually do stuff (change floors/scenes)
        for (int r = 0; r < labels.length; r++) {
            for (int c = 0; c < labels[r].length; c++) {
                String txt = labels[r][c];
                Button b = new Button(txt);
                b.getStyleClass().add("key");
                int val = parseFloor(txt);

                b.setOnAction(e -> {
                    // notify floor change for testing println in main function
                    cb.onGotoFloor(val);
                });

                keypad.add(b, c, r);
                keypadButtons.add(b);
            }
        }

        // add buttons to scene
        StackPane keypadWrap = new StackPane(keypad);
        keypadWrap.getStyleClass().add("panel");

        right.getChildren().addAll(elevDispWrap, keypadWrap, actions);
        center.add(right, 1, 0);

        // construct inventory area
        HBox inventory = new HBox();
        inventory.getStyleClass().add("inventory");
        inventory.setAlignment(Pos.CENTER_LEFT);
        List<StackPane> slots = new ArrayList<>();

        // loop through to create 15 inventory slots
        for (int i = 0; i < 15; i++) {
            final int slotIndex = i;

            StackPane slot = new StackPane();
            slot.getStyleClass().add("slot");

            // click handler: ask callbacks what item is in this slot
            slot.setOnMouseClicked(e -> {
                var items = cb.getInventoryItems();
                GameObject item = (slotIndex < items.size()) ? items.get(slotIndex) : null;
                cb.onInventorySlotClicked(slotIndex, item);
            });

            slots.add(slot);
            inventory.getChildren().add(slot);
        }

        // add the inventory slots to scene
        StackPane invFramed = frame(inventory);
        root.setBottom(invFramed);

        // create scene
        Scene scene = new Scene(root, w, h);
        scene.getStylesheets().add(
                GameUI.class.getResource("/styles/app.css").toExternalForm()
        );

        // fill inventory with current items
        refreshInventorySlots(slots, cb.getInventoryItems());

        // scale everything in the scene
        setupLayout(
                Math.min(scene.getWidth() / BASE_W, scene.getHeight() / BASE_H),
                root, topFramed, center, cRight,
                topbar, inventory, right, elevDisp, cap, digit,
                keypad, keypadButtons, canvas, gameArea, new ArrayList<>(slots)
        );

        return scene;
    }

    /**
     * Setup layout scaling for the game scene
     *
     * @param s scaling factor
     * @param root the root border pane
     * @param topFramed the top framed pane
     * @param center the center grid pane
     * @param cRight the right column constraints
     * @param topbar the top bar HBox
     * @param inventory the inventory HBox
     * @param right the right VBox
     * @param elevDisp the elevator display VBox
     * @param cap the elevator caption label
     * @param digit the elevator digit label
     * @param keypad the keypad grid pane
     * @param keypadButtons list of keypad buttons
     * @param canvas the game canvas
     * @param gameArea the game area stack pane
     * @param slots list of inventory slots
     */
    private static void setupLayout(
            double s,
            BorderPane root, StackPane topFramed, GridPane center, ColumnConstraints cRight,
            HBox topbar, HBox inventory, VBox right, VBox elevDisp, Label cap, Label digit,
            GridPane keypad, List<Button> keypadButtons, Canvas canvas, StackPane gameArea, List<Region> slots
    ) {
        // add padding
        int OUTER_PAD = round(BASE_OUTER_PAD * s);
        int GAP = round(BASE_GAP * s);
        root.setPadding(new Insets(OUTER_PAD));
        center.setHgap(GAP);
        center.setVgap(0);
        center.setPadding(new Insets(GAP, 0, GAP, 0));
        right.setSpacing(GAP);

        // set positions of sections
        int TOPBAR_H = round(BASE_TOPBAR_H * s);
        int RIGHT_W = round(BASE_RIGHT_W * s);
        int INV_H = round(BASE_INV_H * s);

        topbar.setMinHeight(TOPBAR_H);
        topbar.setPrefHeight(TOPBAR_H);
        topbar.setMaxHeight(TOPBAR_H);

        cRight.setPrefWidth(RIGHT_W);
        cRight.setMinWidth(RIGHT_W);
        cRight.setMaxWidth(RIGHT_W);

        inventory.setMinHeight(INV_H);
        inventory.setPrefHeight(INV_H);
        inventory.setMaxHeight(INV_H);
        inventory.setPadding(new Insets(round(15 * s)));
        inventory.setSpacing(round(BASE_SLOT_GAP * s));

        // divide right panel into 3 sections
        right.heightProperty().addListener((o, ov, nv) -> {
            double H = nv.doubleValue();
            elevDisp.setPrefHeight(H * RIGHT_TOP);
            ((Region) ((StackPane) right.getChildren().get(1))).setPrefHeight(H * RIGHT_MID);
            ((Region) right.getChildren().get(2)).setPrefHeight(H * RIGHT_BOT);
        });

        // change font sizes
        elevDisp.setPadding(new Insets(round(10 * s)));

        cap.setStyle("-fx-font-size:" + Math.max(10, round(12 * s)) + "px;");
        digit.setStyle("-fx-font-size:" + Math.max(18, round(40 * s)) + "px; -fx-font-weight:800;");

        // change button sizes
        keypad.setHgap(round(10 * s));
        keypad.setVgap(round(10 * s));
        int KW = round(KEY_W * s), KH = round(KEY_H * s);
        for (Button b : keypadButtons) {
            b.setPrefSize(KW, KH);
        }

        // change inventory sizes
        int SLOT = round(BASE_SLOT_SIZE * s);
        for (Region slot : slots) {
            slot.setPrefSize(SLOT, SLOT);
            slot.setMinSize(SLOT, SLOT);
            slot.setMaxSize(SLOT, SLOT);
        }

        // set canvas size to fill game area
        double pad = 16 * s;
        double w = Math.max(1, gameArea.getWidth() - pad);
        double h = Math.max(1, gameArea.getHeight() - pad);
        canvas.setWidth(w);
        canvas.setHeight(h);
        var g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);
        g.setStroke(Color.web("#7B8794"));
        g.strokeRoundRect(1, 1, w - 2, h - 2, 16 * s, 16 * s);
    }

    /**
     * Helper function to refresh the inventory items
     *
     * @param slots list of inventory slots
     * @param items list of game objects in inventory
     */
    private static void refreshInventorySlots(
            java.util.List<StackPane> slots,
            java.util.List<GameObject> items
    ) {
        for (int i = 0; i < slots.size(); i++) {
            StackPane slot = slots.get(i);
            slot.getChildren().clear();

            if (i < items.size() && items.get(i) != null) {
                GameObject obj = items.get(i);
                if (obj.getImagePath() != null) {
                    Image img = new Image(
                            GameUI.class.getResourceAsStream("/assets/" + obj.getImagePath())
                    );
                    ImageView iv = new ImageView(img);
                    iv.setPreserveRatio(true);
                    iv.setFitWidth(50);
                    iv.setFitHeight(50);
                    slot.getChildren().add(iv);
                }
            }
        }
    }

    /**
     * Helper function to frame a region with a styled border
     *
     * @param r region to frame
     * @return framed stack pane
     */
    private static StackPane frame(Region r) {
        StackPane sp = new StackPane(r);
        sp.getStyleClass().add("frame");
        sp.setPadding(new Insets(8));
        return sp;
    }

    /**
     * Helper function to parse a floor string
     *
     * @param s floor string
     * @return floor number
     */
    private static int parseFloor(String s) {
        if ("G".equals(s)) {
            return 1;
        } else if ("B".equals(s)) {
            return -1;
        }
        return Integer.parseInt(s);
    }

    /**
     * Helper function to round a double to int
     *
     * @param v value
     * @return rounded int value
     */
    private static int round(double v) {
        return (int) Math.round(v);
    }
}
