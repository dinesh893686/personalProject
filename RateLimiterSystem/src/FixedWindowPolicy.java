import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Fixed window counter policy: allows up to {@code limit} requests per {@code windowSizeMillis}.
 * Window boundaries are aligned to evaluation time (not rounded to epoch boundaries) to keep implementation simple.
 */
public class FixedWindowPolicy implements RateLimitPolicy {

    private final int limit;
    private final long windowSizeMillis;
    private final Map<String, WindowState> stateByKey = new ConcurrentHashMap<>();
    private final Map<String, Object> lockByKey = new ConcurrentHashMap<>();

    /**
     * @param limit             maximum number of requests allowed per window (must be > 0).
     * @param windowSizeMillis  duration of each window in milliseconds (must be > 0).
     */
    public FixedWindowPolicy(int limit, long windowSizeMillis) {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be positive");
        }
        if (windowSizeMillis <= 0) {
            throw new IllegalArgumentException("windowSizeMillis must be positive");
        }
        this.limit = limit;
        this.windowSizeMillis = windowSizeMillis;
    }

    @Override
    public boolean allow(String key, long nowMillis) {
        Object lock = lockByKey.computeIfAbsent(key, k -> new Object());
        synchronized (lock) {
            WindowState state = stateByKey.computeIfAbsent(key, k -> new WindowState(nowMillis, 0));
            if (nowMillis - state.windowStartMillis >= windowSizeMillis) {
                // Window expired; reset counter and start time.
                state.windowStartMillis = nowMillis;
                state.count = 0;
            }

            if (state.count < limit) {
                state.count++;
                return true;
            }
            return false;
        }
    }

    private static final class WindowState {
        private long windowStartMillis;
        private int count;

        private WindowState(long windowStartMillis, int count) {
            this.windowStartMillis = windowStartMillis;
            this.count = count;
        }
    }
}


