/**
 * Elevator Escape - FloorRegistry class
 *
 * @file FloorRegistry.java
 * @author Justin
 * @version 1.0
 */
package group06.elevatorescape.UI;

import java.util.function.Consumer;

import group06.elevatorescape.World;
import group06.elevatorescape.character.GameCharacter;
import group06.elevatorescape.location.Location;
import group06.elevatorescape.object.GameObject;
import javafx.scene.layout.Region;

/**
 * FloorRegistry class to manage floor views and interactions.
 */
public class FloorRegistry {

    private final World world;

    private Runnable uiRefresh;
    private Consumer<String> messageCallback;

    /**
     * Constructor for FloorRegistry
     *
     * @param world the game world
     */
    public FloorRegistry(World world) {
        this.world = world;
    }

    /**
     * Set the UI refresh callback
     *
     * @param uiRefresh the code to refresh UI
     */
    public void setUiRefresh(Runnable uiRefresh) {
        this.uiRefresh = uiRefresh;
    }

    /**
     * Set the message callback
     *
     * @param messageCallback the consumer to handle messages
     */
    public void setMessageCallback(Consumer<String> messageCallback) {
        this.messageCallback = messageCallback;
    }

    /**
     * Get the view for a specific floor
     *
     * @param floor the floor number
     * @return the rebuilt view for the floor
     */
    public Region getViewForFloor(int floor) {
        return buildForFloor(floor);
    }

    /**
     * Build each floor based on their floor number
     *
     * @param floor the floor number
     * @return the built view for the floor
     */
    private Region buildForFloor(int floor) {
        // Map floor numbers to location names used in World.loadWorld()
        String locationName = switch (floor) {
            case (-1) ->
                "Basement";
            case 1 ->
                "Floor 1";
            case 2 ->
                "Floor 2";
            case 3 ->
                "Floor 3";
            case 4 ->
                "Floor 4";
            case 5 ->
                "Floor 5";
            case 6 ->
                "Floor 6";
            case 7 ->
                "Floor 7";
            case 8 ->
                "Floor 8";
            case 9 ->
                "Floor 9";
            default ->
                null;
        };

        // get location from world
        Location loc = (locationName == null) ? null : world.getLocation(locationName);

        // fallback for missing locations
        if (loc == null) {
            loc = new Location();
        }

        // essentially a handler for actions like clicking objects and characters
        LocationFloorView view = new LocationFloorView(
                loc,
                new LocationFloorView.Handler() {

            // pick up object and update UI
            @Override
            public void onObjectClicked(GameObject object) {
                String message;

                // pick up pickable object
                if (object.isPickable()) {
                    world.getPlayer().pickUp(object);
                    message = "Picked up: " + object.getName();
                } // if non pickable object gives items without required item
                else if (object.getRequiredItem() == null
                        && object.hasGives()) {
                    for (Integer giveId : object.getGives()) {
                        GameObject give = world.getObject(giveId);
                        if (give != null) {
                            world.getPlayer().pickUp(give);
                        }
                    }
                    object.setGives(null);
                    message = "Picked up items from " + object.getName();
                } // check if object requires an item to use
                else {
                    message = (object.useBy(world.getPlayer(), world));
                }

                if (messageCallback != null && message != null) {
                    messageCallback.accept(message);
                }

                if (uiRefresh != null) {
                    uiRefresh.run();
                }
            }

            // interact with character
            @Override
            public void onCharacterClicked(GameCharacter character) {
                String message = world.getPlayer().interact(character);

                if (messageCallback != null && message != null) {
                    messageCallback.accept(message);
                }

                if (uiRefresh != null) {
                    uiRefresh.run();
                }
            }
        }
        );

        return view.getRoot();
    }

}
