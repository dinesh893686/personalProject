# 🏛️ Rate Limiter Architecture

## 📝 Quick Summary
- `PolicyRegistry` maps users/resources to policies so the core `QuotaManager` can stay generic.
- `FixedWindowPolicy` keeps a per-key counter with window-reset logic; `TokenBucketPolicy` tracks fractional tokens with doubles for smooth refills.
- `QuotaManager` grabs both user and resource policies, short-circuits on the first denial, and uses an injected `TimeProvider` for deterministic tests.
- The test suite covers fixed-window reset, burst/refill behavior, combined enforcement, and multi-user isolation.

## 📊 Visual Overview

```
┌────────────────────────────────────────────────────────────────────────────┐
│                                 QuotaManager                               │
│                                                                            │
│   ┌────────────────────┐        ┌────────────────────┐        ┌──────────┐ │
│   │PolicyRegistry      │        │PolicyRegistry      │        │TimeProvider││
│   │ userPolicies       │        │ resourcePolicies   │        │ (system/mock)││
│   └─────────▲──────────┘        └─────────▲──────────┘        └───────▲──┘ │
│             │                             │                             │    │
│   ┌─────────┴─────────┐        ┌──────────┴─────────┐                   │    │
│   │RateLimitPolicy    │        │RateLimitPolicy      │                   │    │
│   │ (Fixed Window)    │        │ (Token Bucket)      │                   │    │
│   └─────────▲─────────┘        └─────────▲──────────┘                   │    │
│             │                             │                             │    │
│        per-key state                per-key state                  current time │
│                                                                            │    │
│  allowRequest(userId, resourceId, nowMillis) → evaluate user + resource policies │
└────────────────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Flow of `allowRequest`

1. **Lookup Policies**  
   Fetch user-level and resource-level policies (if any) from `PolicyRegistry`.

2. **Evaluate Policies**  
   Each policy executes `allow`, consuming quota atomically. A denial short-circuits the rest of the evaluation.

3. **Composite Decision**  
   If all relevant policies allow the request, return `true`; otherwise `false`.

4. **State Updates**  
   Policies update counters/tokens during evaluation using per-key synchronization.

---

## 🧱 Data Structures

- `ConcurrentHashMap<String, RateLimitPolicy>` for user and resource policy registries.
- `FixedWindowState` (per key): window start timestamp + counter.
- `TokenBucketState` (per key): available tokens + last refill timestamp.
- `Map<String, Object>` for per-key locks to avoid coarse locking.

---

## 🧮 Complexity Analysis

| Operation                                  | Complexity | Notes                                                       |
|--------------------------------------------|------------|-------------------------------------------------------------|
| `allowRequest` lookup                      | O(1)       | Hash map lookups for user & resource policies.              |
| Fixed Window evaluation                    | O(1)       | Counter increment and comparison.                           |
| Token Bucket evaluation                    | O(1)       | Token refill math + comparison.                             |
| Combined evaluation with `u` and `r` keys  | O(1)       | Constant number of policies evaluated per request.          |

Memory usage scales with active `(key -> policy state)` entries; eviction strategies can be layered on later.

---

## 🔐 Concurrency Strategy

- Per-key `Object` locks stored in `ConcurrentHashMap` ensure minimal contention.
- Double-checked locking pattern to lazily create policy state while keeping threads safe.
- Time calculations delegate to `TimeProvider` for deterministic tests and easier mocking.

---

## 🧠 Policy Details

### Fixed Window Counter
- State: `(windowStartMillis, count)`.
- On each request:
  1. If current window expired (`now >= windowStartMillis + windowSize`), reset count & window.
  2. Increment count; allow if count ≤ limit.

### Token Bucket
- State: `(availableTokens, lastRefillTimeMillis)`.
- On each request:
  1. Compute elapsed time; refill tokens accordingly, capped at capacity.
  2. If available tokens ≥ 1 → decrement & allow; else deny.

Both policies implement a shared `RateLimitPolicy` interface enabling polymorphic evaluation.

---

## 🧗 Extensibility Hooks

- Implement `RateLimitPolicy` for additional algorithms (sliding window, leaky bucket).
- Extend `PolicyRegistry` to pull assignments from databases or configuration servers.
- Swap `TimeProvider` with distributed clocks to mitigate skew in clustered environments.
- Decorate `QuotaManager` with caching/metrics for observability.

---

## 🧪 Test Mapping

| Scenario                                         | Test Method                                            |
|--------------------------------------------------|--------------------------------------------------------|
| Fixed window allowed/denied/reset                | `RateLimiterTest#testFixedWindowBasicFlow()`           |
| Token bucket burst + refill                      | `RateLimiterTest#testTokenBucketBurstAndRefill()`      |
| Combined user/resource policies (stricter applies)| `RateLimiterTest#testCombinedPolicies()`               |
| Multi-user isolation                             | `RateLimiterTest#testMultiUserIsolation()`             |
| Deterministic time handling                      | `RateLimiterTest#testDeterministicTimeControl()`       |

---

## 📦 Class Summary

- `TimeProvider`, `SystemTimeProvider`, `MockTimeProvider`
- `RateLimitPolicy` (interface), `FixedWindowPolicy`, `TokenBucketPolicy`
- `PolicyRegistry`
- `QuotaManager`
- `RateLimiterDemo`, `RateLimiterTest`

Each class includes detailed JavaDoc and inline comments for clarity and interview readiness.


