/**
 * Test-only time provider allowing manual advancement of time without sleeping.
 */
public class MockTimeProvider implements TimeProvider {

    private long currentTimeMillis;

    public MockTimeProvider(long initialTimeMillis) {
        this.currentTimeMillis = initialTimeMillis;
    }

    @Override
    public long currentTimeMillis() {
        return currentTimeMillis;
    }

    /**
     * Advances the internal clock by the specified milliseconds.
     *
     * @param deltaMillis amount to increase time by.
     */
    public void advanceMillis(long deltaMillis) {
        if (deltaMillis < 0) {
            throw new IllegalArgumentException("deltaMillis must be non-negative");
        }
        this.currentTimeMillis += deltaMillis;
    }
}


