/**
 * Elevator Escape - TurnCounter class
 *
 * @file TurnCounter.java
 * @author Justin, Xuhua
 * @version 1.0
 */
package group06.elevatorescape;

import java.util.ArrayList;
import java.util.List;

import group06.elevatorescape.observer.IActionObserver;

public class TurnCounter {

    private int limit;
    private int current = 0;
    private final List<IActionObserver> observers = new ArrayList<>();

    /**
     * Constructor for TurnCounter
     *
     * @param limit maximum number of turns
     */
    public TurnCounter(int limit) {
        this.limit = limit;
    }

    /**
     * Increase turn count by 1
     *
     * @return true if turn count was incremented
     */
    public boolean inc() {
        if (current < limit) {
            current++;
            return true;
        }
        return false;
    }

    /**
     * Get the number of remaining turns
     *
     * @return remaining turns
     */
    public int remaining() {
        return limit - current;
    }

    /**
     * Reset turn counter
     *
     * @param limit maximum number of turns
     */
    public void reset(int limit) {
        current = 0;
        this.limit = limit;
    }

    /**
     * Get the current turn count
     *
     * @return current turn count
     */
    public int getTurnCount() {
        return current;
    }

    /**
     * Notify all observers of an action
     */
    public void observeAction() {
        for (IActionObserver observer : observers) {
            observer.onAction();
        }
    }

    /**
     * Add an observer that gets notified on each action.
     *
     * @param observer the observer to add
     */
    public void addObjectObserver(@SuppressWarnings("exports") IActionObserver observer) {
        observers.add(observer);
    }
}
