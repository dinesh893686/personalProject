/**
 * Minimal assertion-based test harness validating acceptance scenarios.
 * Run using {@code java -ea RateLimiterTest}.
 */
public class RateLimiterTest {

    public static void main(String[] args) {
        System.out.println("Running RateLimiter tests...");
        RateLimiterTest test = new RateLimiterTest();
        test.testFixedWindowBasicFlow();
        test.testTokenBucketBurstAndRefill();
        test.testCombinedPolicies();
        test.testMultiUserIsolation();
        test.testDeterministicTimeControl();
        System.out.println("All RateLimiter tests passed.");
    }

    public void testFixedWindowBasicFlow() {
        MockTimeProvider clock = new MockTimeProvider(0L);
        PolicyRegistry registry = new PolicyRegistry();
        registry.registerUserPolicy("u1", new FixedWindowPolicy(3, 10_000));

        QuotaManager quotaManager = new QuotaManager(registry, clock);

        assert quotaManager.allowRequest("u1", "r1", clock.currentTimeMillis());
        clock.advanceMillis(1_000);
        assert quotaManager.allowRequest("u1", "r1", clock.currentTimeMillis());
        clock.advanceMillis(1_000);
        assert quotaManager.allowRequest("u1", "r1", clock.currentTimeMillis());
        clock.advanceMillis(1_000);
        assert !quotaManager.allowRequest("u1", "r1", clock.currentTimeMillis());
        clock.advanceMillis(7_000); // window reset
        assert quotaManager.allowRequest("u1", "r1", clock.currentTimeMillis());
    }

    public void testTokenBucketBurstAndRefill() {
        MockTimeProvider clock = new MockTimeProvider(0L);
        PolicyRegistry registry = new PolicyRegistry();
        registry.registerUserPolicy("burstUser", new TokenBucketPolicy(5, 1));

        QuotaManager quotaManager = new QuotaManager(registry, clock);

        for (int i = 0; i < 5; i++) {
            assert quotaManager.allowRequest("burstUser", "r", clock.currentTimeMillis());
        }
        assert !quotaManager.allowRequest("burstUser", "r", clock.currentTimeMillis());
        clock.advanceMillis(2_000); // refill 2 tokens
        assert quotaManager.allowRequest("burstUser", "r", clock.currentTimeMillis());
    }

    public void testCombinedPolicies() {
        MockTimeProvider clock = new MockTimeProvider(0L);
        PolicyRegistry registry = new PolicyRegistry();
        registry.registerUserPolicy("u2", new TokenBucketPolicy(10, 1));
        registry.registerResourcePolicy("r2", new FixedWindowPolicy(2, 60_000));

        QuotaManager quotaManager = new QuotaManager(registry, clock);

        assert quotaManager.allowRequest("u2", "r2", clock.currentTimeMillis());
        clock.advanceMillis(1_000);
        assert quotaManager.allowRequest("u2", "r2", clock.currentTimeMillis());
        clock.advanceMillis(1_000);
        assert !quotaManager.allowRequest("u2", "r2", clock.currentTimeMillis()) : "Resource policy should deny third request within window";
    }

    public void testMultiUserIsolation() {
        MockTimeProvider clock = new MockTimeProvider(0L);
        PolicyRegistry registry = new PolicyRegistry();
        registry.registerUserPolicy("u1", new FixedWindowPolicy(3, 10_000));
        registry.registerUserPolicy("u2", new FixedWindowPolicy(5, 10_000));

        QuotaManager quotaManager = new QuotaManager(registry, clock);

        assert quotaManager.allowRequest("u1", "resource", clock.currentTimeMillis());
        assert quotaManager.allowRequest("u2", "resource", clock.currentTimeMillis());

        // Exhaust u1 but leave u2 unaffected.
        clock.advanceMillis(500);
        assert quotaManager.allowRequest("u1", "resource", clock.currentTimeMillis());
        clock.advanceMillis(500);
        assert quotaManager.allowRequest("u1", "resource", clock.currentTimeMillis());
        clock.advanceMillis(500);
        assert !quotaManager.allowRequest("u1", "resource", clock.currentTimeMillis());

        // u2 still has quota.
        clock.advanceMillis(100);
        assert quotaManager.allowRequest("u2", "resource", clock.currentTimeMillis());
    }

    public void testDeterministicTimeControl() {
        MockTimeProvider clock = new MockTimeProvider(10_000L);
        PolicyRegistry registry = new PolicyRegistry();
        registry.registerUserPolicy("timeUser", new FixedWindowPolicy(1, 1_000));

        QuotaManager quotaManager = new QuotaManager(registry, clock);

        assert quotaManager.allowRequest("timeUser", "r", clock.currentTimeMillis());
        assert !quotaManager.allowRequest("timeUser", "r", clock.currentTimeMillis());
        clock.advanceMillis(1_000);
        assert quotaManager.allowRequest("timeUser", "r", clock.currentTimeMillis());
    }
}


