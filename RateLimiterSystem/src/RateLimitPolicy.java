/**
 * Strategy contract representing a rate limiting algorithm.
 * Implementations must be thread-safe.
 */
public interface RateLimitPolicy {

    /**
     * Evaluates whether a request associated with {@code key} is allowed at {@code nowMillis}.
     * Implementations may mutate internal state (e.g., counters, tokens) while evaluating.
     *
     * @param key        logical key (user or resource identifier).
     * @param nowMillis  current time in milliseconds.
     * @return {@code true} if the request should be allowed and quota consumed, {@code false} otherwise.
     */
    boolean allow(String key, long nowMillis);
}


