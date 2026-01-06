# 🎤 Interview Questions – Rate Limiter / Quota Manager

## 📚 Table of Contents
1. [Basic Questions](#basic-questions)
2. [Intermediate Questions](#intermediate-questions)
3. [Advanced Questions](#advanced-questions)
4. [System Design Questions](#system-design-questions)
5. [Follow-up Questions from Prompt](#follow-up-questions-from-prompt)
6. [Coding Challenges](#coding-challenges)

---

## Basic Questions

### Q1: What is the difference between Fixed Window and Token Bucket policies?
**Answer:** Fixed Window counts requests within discrete intervals, resetting at boundaries. Token Bucket refills tokens continuously up to capacity, enabling short bursts while enforcing average rate.

### Q2: What data structure do you use to store counters?
**Answer:** `ConcurrentHashMap` keyed by `(userId, resourceId)` or policy owner, each storing state objects (window counters or token bucket state).

### Q3: How do you reset the fixed window counter?
**Answer:** Compare `nowMillis` with `windowStartMillis + windowSize`. If exceeded, reset counter to 0 and set `windowStartMillis = nowMillis`.

### Q4: How do you handle a request when no policy is configured?
**Answer:** Allow by default (no restriction), but design allows plugging a default/global policy if required.

---

## Intermediate Questions

### Q5: What is the time complexity of `allowRequest`?
**Answer:** O(1). Hash map lookups for policies plus constant-time operations within each policy evaluation.

### Q6: How do you ensure thread safety?
**Answer:** Use per-key locks or atomic operations. In the implementation, each policy maintains a `ConcurrentHashMap<String, Object>` of lock objects, ensuring only the state for a specific key is synchronized.

### Q7: How does the Token Bucket refill work?
**Answer:** Compute elapsed time since last refill, multiply by refill rate, add to available tokens, and cap at capacity. Update `lastRefillTimeMillis` accordingly.

### Q8: How do you combine user-level and resource-level policies?
**Answer:** Evaluate both; only allow if all return true. If either denies, short-circuit to false.

---

## Advanced Questions

### Q9: How would you implement sliding window counters?
**Answer:** Use multiple mini-buckets (rolling window) or a queue of timestamps (sliding log). Each option trades memory for accuracy.

### Q10: How can you reduce contention for hot keys?
**Answer:** Use lock striping, atomic primitives, or sharded counters per CPU core to minimize blocking.

### Q11: How would you implement distributed rate limiting?
**Answer:** Employ Redis with `INCR` + TTL for fixed window, Lua scripts for token buckets, or build a dedicated rate limiter service with consensus (e.g., using Raft/ZooKeeper).

### Q12: How do you expire idle entries to bound memory?
**Answer:** Track last access time, run periodic cleanup, or leverage `ConcurrentHashMap` with `WeakReference` value holders and scheduled executors.

---

## System Design Questions

### Q13: How would you design rate limiting at API gateway scale?
**Answer:** Deploy a centralized rate limiter service or cluster, use consistent hashing to shard keys, replicate state, and expose a low-latency RPC interface.

### Q14: How would you handle clock skew across nodes?
**Answer:** Rely on monotonic clocks, sync via NTP, or use centralized counters. For token buckets, consider server-generated timestamps instead of client-provided values.

### Q15: What metrics should a production limiter emit?
**Answer:** Allowed/denied counts, remaining quota, policy hits, latency, error rates, and saturation metrics for monitoring.

### Q16: How to test policies without waiting for real time to pass?
**Answer:** Inject a `TimeProvider` abstraction; in tests, use `MockTimeProvider` to advance time deterministically.

---

## Follow-up Questions from Prompt

### Algorithm Trade-offs
- **Why choose Token Bucket vs Fixed Window vs Sliding Window?**  
  Token Bucket handles bursts, Fixed Window is simple but imprecise at boundaries, Sliding Window is accurate but heavier. Choose based on business tolerance.

### Concurrency
- **Where could race conditions occur?**  
  Shared counters/tokens; avoid by locking per key or using atomic compare-and-set loops.

### Distributed Enforcement
- **How to scale across multiple nodes?**  
  Centralized store (Redis), gossip protocols, or global rate limiter services with replication and consensus.

### Clock Skew
- **Behavior under skew & mitigation?**  
  Requests may be allowed/denied incorrectly. Mitigate with monotonic clocks, central timing, or additional tolerance buffers.

### Memory & Eviction
- **How to evict stale keys?**  
  TTL timestamps, background sweepers, or size-based eviction (LRU).

### High-throughput Optimization
- **Reduce locking contention?**  
  Use atomic data types, partitioned locks, or algorithm-specific optimizations like leaky bucket approximations.

### Accuracy vs Performance
- **Discuss sliding window vs fixed window.**  
  Sliding window offers accuracy but costs more memory/CPU; fixed window is coarse but fast. Hybrid (windowed counter) offers balance.

### Testing
- **Deterministic timing tests?**  
  Mock clock; avoid sleeps. Provided `MockTimeProvider` showcases this.

### Failure Scenarios
- **What if Redis goes down?**  
  Decide on fail-open vs fail-closed based on business requirement, implement fallback caches or circuit breakers.

### Metrics & Monitoring
- **Which metrics matter?**  
  Allowed/denied ratio, token levels, request rates, policy breaching, latency. Provide to dashboards/alerts.

All follow-up questions from the prompt are explicitly addressed.

---

## Coding Challenges

1. Implement sliding window log policy.
2. Add distributed storage using Redis with Lua scripts.
3. Integrate per-policy TTL eviction.
4. Expose REST endpoints for policy configuration and quota checks.
5. Emit Micrometer/Prometheus metrics for observability.

Use these challenges to deepen mastery or extend the project during interviews.


