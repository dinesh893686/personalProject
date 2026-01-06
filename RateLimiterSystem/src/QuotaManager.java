/**
 * Facade exposing the {@code allowRequest} API while coordinating registered policies.
 */
public class QuotaManager {

    private final PolicyRegistry policyRegistry;
    private final TimeProvider timeProvider;

    public QuotaManager(PolicyRegistry policyRegistry, TimeProvider timeProvider) {
        this.policyRegistry = policyRegistry;
        this.timeProvider = timeProvider;
    }

    /**
     * Evaluates whether the request should be allowed at current system time.
     *
     * @param userId     user identifier.
     * @param resourceId resource identifier.
     * @return true if allowed and quota consumed, false otherwise.
     */
    public boolean allowRequest(String userId, String resourceId) {
        return allowRequest(userId, resourceId, timeProvider.currentTimeMillis());
    }

    /**
     * Evaluates whether the request should be allowed at {@code nowMillis}.
     *
     * @param userId     user identifier.
     * @param resourceId resource identifier.
     * @param nowMillis  evaluation timestamp.
     * @return true if allowed and quota consumed, false otherwise.
     */
    public boolean allowRequest(String userId, String resourceId, long nowMillis) {
        boolean userAllowed = evaluate(policyRegistry.getUserPolicy(userId), userId, nowMillis);
        if (!userAllowed) {
            return false;
        }

        boolean resourceAllowed = evaluate(policyRegistry.getResourcePolicy(resourceId), resourceId, nowMillis);
        return resourceAllowed;
    }

    private boolean evaluate(RateLimitPolicy policy, String key, long nowMillis) {
        if (policy == null) {
            return true;
        }
        return policy.allow(key, nowMillis);
    }
}


