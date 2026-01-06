/**
 * Abstraction over retrieving current time in milliseconds.
 * Allows injection of deterministic clocks for testing.
 */
public interface TimeProvider {

    /**
     * Returns current time in milliseconds.
     *
     * @return current time.
     */
    long currentTimeMillis();
}


