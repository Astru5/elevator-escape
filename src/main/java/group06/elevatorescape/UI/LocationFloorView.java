/**
 * Elevator Escape - LocationFloorView class
 *
 * @file LocationFloorView.java
 * @author Justin
 * @version 1.0
 */
package group06.elevatorescape.UI;

import group06.elevatorescape.character.GameCharacter;
import group06.elevatorescape.location.Location;
import group06.elevatorescape.object.GameObject;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Region;

/**
 * This class creates the floor view aka makes characters, bg and objects
 * visible
 */
public class LocationFloorView {

    private final AnchorPane root = new AnchorPane();

    /**
     * Handler interface for object and character clicks
     */
    public interface Handler {

        void onObjectClicked(GameObject object);

        void onCharacterClicked(GameCharacter character);
    }

    /**
     * Constructor for LocationFloorView
     *
     * @param location the location to display
     * @param handler the handler for clicks
     */
    public LocationFloorView(Location location, Handler handler) {
        root.getStyleClass().add("floor-root");

        // Background Image
        if (location.getImagePath() != null) {
            Image bgImg = new Image(
                    getClass().getResourceAsStream("/assets/" + location.getImagePath())
            );

            // Background properties
            ImageView bgView = new ImageView(bgImg);
            bgView.setPreserveRatio(false);
            bgView.setSmooth(true);
            bgView.fitWidthProperty().bind(root.widthProperty());
            bgView.fitHeightProperty().bind(root.heightProperty());
            bgView.setManaged(false);
            root.getChildren().add(bgView);
        }

        // Load objects
        for (GameObject obj : location.getObjects()) {
            if (obj.getImagePath() == null) {
                continue;
            }

            Image img = new Image(
                    getClass().getResourceAsStream("/assets/" + obj.getImagePath())
            );
            // image properties
            ImageView iv = new ImageView(img);
            iv.setPreserveRatio(true);
            iv.setFitWidth(obj.getSize());
            iv.setFitHeight(obj.getSize());
            iv.setManaged(false);
            // position
            iv.setLayoutX(obj.getX());
            iv.setLayoutY(obj.getY());
            // action when clicked
            iv.setOnMouseClicked(e -> {
                if (e.getButton() == MouseButton.PRIMARY && handler != null) {
                    handler.onObjectClicked(obj);
                }
            });

            root.getChildren().add(iv);
        }

        // Characters
        for (GameCharacter ch : location.getCharacters()) {
            if (ch.getImagePath() == null) {
                continue;
            }

            Image img = new Image(
                    getClass().getResourceAsStream("/assets/" + ch.getImagePath())
            );
            // image properties
            ImageView iv = new ImageView(img);
            iv.setPreserveRatio(true);
            iv.setFitWidth(ch.getSize());
            iv.setFitHeight(ch.getSize());
            iv.setManaged(false);
            // position
            iv.setLayoutX(ch.getX());
            iv.setLayoutY(ch.getY());
            // action when clicked
            iv.setOnMouseClicked(e -> {
                if (e.getButton() == MouseButton.PRIMARY && handler != null) {
                    handler.onCharacterClicked(ch);
                }
            });

            root.getChildren().add(iv);
        }
    }

    /**
     * Get the root region of this view
     *
     * @return the root region
     */
    public Region getRoot() {
        return root;
    }

}
