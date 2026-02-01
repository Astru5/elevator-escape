/**
 * Elevator Escape - SceneLookup Unit Tests
 *
 * @file SceneLookupTest.java
 * @author Xuhua
 * @version 1.0
 */
package group06.elevatorescape.utils;

import java.util.Objects;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/**
 * Utility helpers for tests that need to find JavaFX controls in a scene graph.
 */
public final class SceneLookup {

    private SceneLookup() {
        // utility class
        // prevent instantiation by making the constructor private
        // hence the final keyword on the class
    }

    /**
     * Utility used by the restart/quit tests to retrieve a specific button by
     * its text label. It scans the scene graph for nodes with the `.button`
     * style class and returns the first {@link Button} whose displayed text
     * matches the requested value.
     *
     * @implNote `Scene` (like all other GUI utilities framework) constructs all
     * UI elements in a graph; getter `getRoot()` returns the root node of the
     * scene graph. From there, we can call `lookupAll(String)` with a CSS-style
     * selector to find all nodes that match the given style class. We filter
     * those nodes to find only `Button` instances, then check each button's
     * displayed text to find the one we want.
     *
     * Another interesting function is `findFirst()`, which returns an
     * `Optional<Button>` that either contains the first matching button or is
     * empty if no such button exists. This is useful for safely handling cases
     * where the button might not be found without causing a runtime error.
     * `Optional` is a generic (template) class and it is specialized here to
     * hold `Button` objects.
     *
     * @param scene the scene to search
     * @param text the button text to look for
     * @return the first button with the given text, or `null` if no such button
     * exists
     *
     * @see
     * <a href="https://docs.oracle.com/javase/8/javafx/api/javafx/scene/Scene.html">Scene</a>
     */
    public static Button findButton(Scene scene, String text) {
        Objects.requireNonNull(scene, "scene must not be null");
        Objects.requireNonNull(text, "text must not be null");

        return (Button) scene.getRoot() // Get the root node of the scene graph
                .lookupAll(".button") // Find all nodes with the 'button' style class
                .stream() // Convert the set to a stream for processing
                .filter(node -> node instanceof Button) // We are only interested in elements of class Button
                .map(node -> (Button) node) // Cast Node to Button
                .filter(btn -> text.equals(btn.getText())) // Match button by its displayed text
                .findFirst() // Find the first matching button
                .orElse(null);                              // Return the button or null if not found
    }

    /**
     * Locate the first label whose displayed text matches {@code text}.
     *
     * @implNote Similar to {@link #findButton(Scene, String)} but for
     * {@link Label} controls. For detailed explanation of the implementation,
     * see the doc comment of {@link #findButton(Scene, String)}.
     *
     * @param scene scene to search
     * @param text text content to match exactly
     * @return matching Label or {@code null} when not found
     */
    public static Label findLabel(Scene scene, String text) {
        Objects.requireNonNull(scene, "scene must not be null");
        Objects.requireNonNull(text, "text must not be null");

        return (Label) scene.getRoot()
                .lookupAll(".label")
                .stream()
                .filter(node -> node instanceof Label)
                .map(node -> (Label) node)
                .filter(lbl -> text.equals(lbl.getText()))
                .findFirst()
                .orElse(null);
    }
}
