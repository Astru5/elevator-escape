/**
 * Elevator Escape - FxRunnable Unit Tests
 *
 * @file FxRunnableTest.java
 * @author Xuhua
 * @version 1.0
 */
package group06.elevatorescape.utils;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertTrue;

import javafx.application.Platform;

/**
 * Utility class to run tasks on the JavaFX application thread.
 */
public class FxRunnable {

    private final static int TEST_FUTURE_TASK_TIMEOUT_SECONDS = 1;

    /**
     * Runs the given callable on the JavaFX application thread and waits for
     * the result.
     *
     * @param <T> the return type of the callable
     * @param callable the callable to execute
     * @return the result of the callable
     * @throws Exception if the callable throws an exception
     */
    public static <T> T runOnFxThread(Callable<T> callable) throws Exception {
        if (Platform.isFxApplicationThread()) {
            return callable.call();
        }
        FutureTask<T> future = new FutureTask<>(callable);
        Platform.runLater(future);
        return future.get(TEST_FUTURE_TASK_TIMEOUT_SECONDS, TimeUnit.SECONDS);
    }

    public static void initToolkit() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException alreadyStarted) {
            latch.countDown();
        }
        assertTrue(latch.await(TEST_FUTURE_TASK_TIMEOUT_SECONDS, TimeUnit.SECONDS), "JavaFX platform failed to start");
        FxRunnable.runOnFxThread(() -> {
            Platform.setImplicitExit(false);
            return null;
        });
    }
}
