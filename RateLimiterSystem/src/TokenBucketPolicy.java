import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token bucket policy with configurable capacity and refill rate.
 * Tokens refill continuously based on elapsed time; a request consumes exactly one token.
 */
public class TokenBucketPolicy implements RateLimitPolicy {

    private final double capacity;
    private final double tokensPerMillis;
    private final Map<String, BucketState> stateByKey = new ConcurrentHashMap<>();
    private final Map<String, Object> lockByKey = new ConcurrentHashMap<>();

    /**
     * @param capacity           maximum number of tokens stored in the bucket (must be > 0).
     * @param refillTokensPerSecond number of tokens refilled per second (must be >= 0).
     */
    public TokenBucketPolicy(double capacity, double refillTokensPerSecond) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        if (refillTokensPerSecond < 0) {
            throw new IllegalArgumentException("refillTokensPerSecond must be non-negative");
        }
        this.capacity = capacity;
        this.tokensPerMillis = refillTokensPerSecond / 1000.0;
    }

    @Override
    public boolean allow(String key, long nowMillis) {
        Object lock = lockByKey.computeIfAbsent(key, k -> new Object());
        synchronized (lock) {
            BucketState state = stateByKey.computeIfAbsent(key, k -> new BucketState(capacity, nowMillis));
            refillTokens(state, nowMillis);

            if (state.availableTokens >= 1.0d) {
                state.availableTokens -= 1.0d;
                state.lastRefillTimeMillis = nowMillis;
                return true;
            }
            return false;
        }
    }

    private void refillTokens(BucketState state, long nowMillis) {
        long elapsedMillis = Math.max(0, nowMillis - state.lastRefillTimeMillis);
        if (elapsedMillis <= 0) {
            return;
        }
        double tokensToAdd = elapsedMillis * tokensPerMillis;
        state.availableTokens = Math.min(capacity, state.availableTokens + tokensToAdd);
        state.lastRefillTimeMillis = nowMillis;
    }

    private static final class BucketState {
        private double availableTokens;
        private long lastRefillTimeMillis;

        private BucketState(double initialTokens, long nowMillis) {
            this.availableTokens = initialTokens;
            this.lastRefillTimeMillis = nowMillis;
        }
    }
}


