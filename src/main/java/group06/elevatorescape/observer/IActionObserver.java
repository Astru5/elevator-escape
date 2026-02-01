package group06.elevatorescape.observer;

/**
 * Observer interface for receiving action events in the game.
 *
 * <p>
 * Classes implementing this interface can be registered with components such as
 * {@code TurnCounter} or any other system that emits "action" notifications.
 * Whenever an action occurs, the observable component triggers
 * {@link #onAction()}.</p>
 *
 * <p>
 * This interface follows the standard Observer pattern and is intended to
 * decouple game logic from UI updates, logging, or other event-driven
 * behavior.</p>
 */
public interface IActionObserver {

    /**
     * Called when an action occurs in the observed component. Implementing
     * classes define the behavior executed in response.
     */
    public abstract void onAction();
}
