/**
 * Elevator Escape - TurnCounter Unit Tests
 *
 * @file TurnCounterTest.java
 * @author Xuhua
 * @version 1.0
 */
package group06.elevatorescape;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import group06.elevatorescape.observer.IActionObserver;

/**
 * Unit tests for TurnCounter class.
 */
class TurnCounterTest {

    private TurnCounter counter;

    @BeforeEach
    @SuppressWarnings("unused")
    void setUp() {
        counter = new TurnCounter(5);
    }

    @Test
    void testInitialState() {
        assertEquals(0, counter.getTurnCount());
        assertEquals(5, counter.remaining());
    }

    @Test
    void testIncrementWithinLimit() {
        assertTrue(counter.inc());
        assertEquals(1, counter.getTurnCount());
        assertEquals(4, counter.remaining());
    }

    @Test
    void testIncrementUntilLimit() {
        for (int i = 0; i < 5; i++) {
            assertTrue(counter.inc());
        }

        assertEquals(5, counter.getTurnCount());
        assertEquals(0, counter.remaining());
        assertFalse(counter.inc());  // should not exceed limit
    }

    @Test
    void testReset() {
        counter.inc();
        counter.inc();
        assertEquals(2, counter.getTurnCount());

        counter.reset(3);

        assertEquals(0, counter.getTurnCount());
        assertEquals(3, counter.remaining());
    }

    @Test
    void testObserverNotified() {
        TestObserver observer = new TestObserver();
        counter.addObjectObserver(observer);

        assertEquals(0, observer.callCount);

        counter.observeAction();
        counter.observeAction();

        assertEquals(2, observer.callCount);
    }

    // Simple manual mock
    static class TestObserver implements IActionObserver {

        int callCount = 0;

        @Override
        public void onAction() {
            callCount++;
        }
    }
}
