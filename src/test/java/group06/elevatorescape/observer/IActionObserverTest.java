/**
 * Elevator Escape - IActionObserver Unit Tests
 *
 * @file IActionObserverTest.java
 * @author Xuhua
 * @version 1.0
 */
package group06.elevatorescape.observer;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for IActionObserver. Since IActionObserver is an interface, tests
 * verify the contract by using a minimal implementation.
 */
class IActionObserverTest {

    @Test
    void testOnActionIsInvoked() {
        /**
         * Create a minimal implementation of IActionObserver for testing
         * purposes.
         */
        class TestObserver implements IActionObserver {

            boolean called = false;

            @Override
            public void onAction() {
                called = true;
            }
        }

        TestObserver observer = new TestObserver();

        // Act: simulate an action
        observer.onAction();

        // Assert: the observer must record the event
        assertTrue(observer.called, "onAction() should have been invoked");
    }
}
