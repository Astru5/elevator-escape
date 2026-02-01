/**
 * Elevator Escape - GameOverScreen class
 *
 * @file GameOverScreen.java
 * @author Justin, Xuhua
 * @version 1.0
 */
package group06.elevatorescape.UI;

import java.util.Objects;

import group06.elevatorescape.Main;
import group06.elevatorescape.TurnCounter;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Game Over screen
 */
public class GameOverScreen {

    /**
     * Create the Game Over screen
     *
     * @param primaryStage app window
     * @param turnCounter turn counter
     * @param showStartScreen function to show start screen
     * @param turnLimit maximum number of turns
     * @return the game over scene
     */
    public static Scene create(Stage primaryStage, TurnCounter turnCounter, Runnable showStartScreen, int turnLimit) {
        double w = 1280;
        double h = 720;

        // BG Image
        Image img = new Image(
                Objects.requireNonNull(
                        GameOverScreen.class.getResourceAsStream("/assets/bad_ending.png"),
                        "Missing /assets/bad_ending.png"
                )
        );

        ImageView bgView = new ImageView(img);
        bgView.setPreserveRatio(true);
        bgView.setSmooth(true);
        bgView.setFitWidth(w);
        bgView.setFitHeight(h);
        bgView.setManaged(false);

        // Text
        Label title = new Label("Game Over");
        title.setStyle("-fx-text-fill:#ffffff; -fx-font-size:64px; -fx-font-weight:800;");

        Label info = new Label("You have used all your turns.");
        info.setStyle("-fx-text-fill:#cfd7e2; -fx-font-size:24px;");

        // Buttons
        Button restartBtn = new Button("Restart");
        restartBtn.getStyleClass().add("btn-primary");
        restartBtn.setPrefSize(220, 64);
        restartBtn.setOnAction(e -> {
            turnCounter.reset(turnLimit);
            showStartScreen.run();
        });

        Button quitBtn = new Button("Quit");
        quitBtn.getStyleClass().add("btn-primary");
        quitBtn.setPrefSize(220, 64);
        quitBtn.setOnAction(e -> primaryStage.close());

        VBox actions = new VBox(14, restartBtn, quitBtn);
        actions.setAlignment(Pos.CENTER);

        VBox content = new VBox(24, title, info, actions);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(20));

        StackPane root = new StackPane(bgView, content);
        root.setStyle("-fx-background-color:#000000;");

        Scene scene = new Scene(root, w, h);
        scene.getStylesheets().add(
                Objects.requireNonNull(
                        Main.class.getResource("/styles/app.css"),
                        "Missing /styles/app.css"
                ).toExternalForm()
        );

        primaryStage.setScene(scene);
        return scene;
    }
}
