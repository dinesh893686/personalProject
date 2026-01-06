/**
 * Console demo illustrating the acceptance scenarios described in the prompt.
 */
public class RateLimiterDemo {

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("         RATE LIMITER / QUOTA DEMO");
        System.out.println("==============================================\n");

        runFixedWindowScenario();
        runTokenBucketScenario();
        runCombinedPolicyScenario();
        runMultiUserIsolationScenario();

        System.out.println("\nAll demo scenarios completed.");
    }

    private static void runFixedWindowScenario() {
        System.out.println(">>> Scenario 1: Fixed Window Counter");

        PolicyRegistry registry = new PolicyRegistry();
        registry.registerUserPolicy("u1", new FixedWindowPolicy(3, 10_000));

        QuotaManager quotaManager = new QuotaManager(registry, new SystemTimeProvider());

        long baseTime = System.currentTimeMillis();

        System.out.println("t=0s:  " + quotaManager.allowRequest("u1", "r1", baseTime));
        System.out.println("t=1s:  " + quotaManager.allowRequest("u1", "r1", baseTime + 1_000));
        System.out.println("t=2s:  " + quotaManager.allowRequest("u1", "r1", baseTime + 2_000));
        System.out.println("t=3s:  " + quotaManager.allowRequest("u1", "r1", baseTime + 3_000));
        System.out.println("t=10s: " + quotaManager.allowRequest("u1", "r1", baseTime + 10_000));
        System.out.println();
    }

    private static void runTokenBucketScenario() {
        System.out.println(">>> Scenario 2: Token Bucket Burst + Refill");

        PolicyRegistry registry = new PolicyRegistry();
        registry.registerUserPolicy("bucketUser", new TokenBucketPolicy(5, 1));

        QuotaManager quotaManager = new QuotaManager(registry, new SystemTimeProvider());
        long baseTime = System.currentTimeMillis();

        for (int i = 0; i < 5; i++) {
            System.out.println("Burst request " + (i + 1) + ": " + quotaManager.allowRequest("bucketUser", "rX", baseTime));
        }
        System.out.println("Immediate extra request: " + quotaManager.allowRequest("bucketUser", "rX", baseTime));
        System.out.println("After 2s refill: " + quotaManager.allowRequest("bucketUser", "rX", baseTime + 2_000));
        System.out.println();
    }

    private static void runCombinedPolicyScenario() {
        System.out.println(">>> Scenario 3: Combined User & Resource Policies");

        PolicyRegistry registry = new PolicyRegistry();
        registry.registerUserPolicy("u2", new TokenBucketPolicy(10, 1));
        registry.registerResourcePolicy("r2", new FixedWindowPolicy(2, 60_000));

        QuotaManager quotaManager = new QuotaManager(registry, new SystemTimeProvider());
        long baseTime = System.currentTimeMillis();

        System.out.println("Request 1: " + quotaManager.allowRequest("u2", "r2", baseTime));
        System.out.println("Request 2: " + quotaManager.allowRequest("u2", "r2", baseTime + 1_000));
        System.out.println("Request 3: " + quotaManager.allowRequest("u2", "r2", baseTime + 2_000));
        System.out.println();
    }

    private static void runMultiUserIsolationScenario() {
        System.out.println(">>> Scenario 4: Multi-User Isolation");

        PolicyRegistry registry = new PolicyRegistry();
        registry.registerUserPolicy("u1", new FixedWindowPolicy(3, 10_000));
        registry.registerUserPolicy("u2", new FixedWindowPolicy(5, 10_000));

        QuotaManager quotaManager = new QuotaManager(registry, new SystemTimeProvider());
        long baseTime = System.currentTimeMillis();

        System.out.println("u1 request: " + quotaManager.allowRequest("u1", "r1", baseTime));
        System.out.println("u2 request: " + quotaManager.allowRequest("u2", "r1", baseTime));
        System.out.println("u1 request: " + quotaManager.allowRequest("u1", "r1", baseTime + 1_000));
        System.out.println("u2 request: " + quotaManager.allowRequest("u2", "r1", baseTime + 1_000));
        System.out.println();
    }
}


