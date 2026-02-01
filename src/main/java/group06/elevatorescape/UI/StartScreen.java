/**
 * Elevator Escape - StartScreen class
 *
 * @file StartScreen.java
 * @author Justin, Yu
 * @version 1.0
 */
package group06.elevatorescape.UI;

import java.util.Objects;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Start screen UI
 */
public class StartScreen {

    // Layout parameters
    private static final double BTN_WIDTH = 220;
    private static final double BTN_HEIGHT = 64;
    private static final double BTN_SPACING = 18;
    private static final double RIGHT_GAP = 160;
    private static final double V_LIFT = -80;

    /**
     * Create the start screen
     *
     * @param w scene width
     * @param h scene height
     * @param onStart callback invoked when "Start" is clicked
     * @param onQuit callback invoked when "Quit" is clicked
     */
    public static Scene create(double w, double h, Runnable onStart, Runnable onQuit) {
        // Background image
        Image img = new Image(StartScreen.class.getResourceAsStream("/assets/cover.png"));
        ImageView iv = new ImageView(img);
        iv.setPreserveRatio(true);
        iv.setSmooth(true);
        iv.setFitWidth(w);
        iv.setFitHeight(h);
        iv.setManaged(false);

        // Buttons
        Button btnStart = new Button("Start");
        btnStart.setPrefSize(BTN_WIDTH, BTN_HEIGHT);
        btnStart.getStyleClass().add("btn-primary");
        btnStart.setOnAction(e -> onStart.run());

        Button btnQuit = new Button("Quit");
        btnQuit.setPrefSize(BTN_WIDTH, BTN_HEIGHT);
        btnQuit.getStyleClass().add("btn-primary");
        btnQuit.setOnAction(e -> onQuit.run());

        // Right-aligned vertical menu
        VBox menu = new VBox(BTN_SPACING, btnStart, btnQuit);
        menu.setAlignment(Pos.CENTER_RIGHT);
        StackPane.setAlignment(menu, Pos.CENTER_RIGHT);
        StackPane.setMargin(menu, new Insets(0, RIGHT_GAP, 0, 0));
        menu.setTranslateY(V_LIFT);

        // Root container
        StackPane root = new StackPane(iv, menu);
        root.setStyle("-fx-background-color:#111111;");

        Scene scene = new Scene(root, w, h);
        // Load stylesheet
        scene.getStylesheets().add(
                Objects.requireNonNull(
                        StartScreen.class.getResource("/styles/app.css"),
                        "Missing /styles/app.css"
                ).toExternalForm()
        );
        return scene;
    }
}
