import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registry responsible for storing policy assignments for users and resources.
 * Supports dynamic registration at runtime.
 */
public class PolicyRegistry {

    private final Map<String, RateLimitPolicy> userPolicies = new ConcurrentHashMap<>();
    private final Map<String, RateLimitPolicy> resourcePolicies = new ConcurrentHashMap<>();

    public void registerUserPolicy(String userId, RateLimitPolicy policy) {
        userPolicies.put(userId, policy);
    }

    public void registerResourcePolicy(String resourceId, RateLimitPolicy policy) {
        resourcePolicies.put(resourceId, policy);
    }

    public RateLimitPolicy getUserPolicy(String userId) {
        return userPolicies.get(userId);
    }

    public RateLimitPolicy getResourcePolicy(String resourceId) {
        return resourcePolicies.get(resourceId);
    }
}


