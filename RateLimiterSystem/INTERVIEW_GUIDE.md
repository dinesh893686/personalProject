# 🎯 Rate Limiter Interview Guide

Use this guide to run thorough interviews, assess designs, and coach candidates through the rate limiter problem.

---

## 🧭 Interview Flow

1. **Prompt**  
   > “Implement `allowRequest(userId, resourceId, nowMillis)` that enforces per-user and per-resource rate limits. Support Fixed Window Counter and Token Bucket policies.”

2. **Clarify Requirements**  
   Candidates should ask about:
   - Time window sizes, limits, capacity, refill rates.
   - Whether user & resource policies both apply (answer: yes, stricter wins).
   - Thread safety expectations (multiple concurrent callers).
   - In-memory vs distributed storage (for the exercise, in-memory is fine).

3. **Design Outline**  
   - Policy abstraction (Strategy Pattern).
   - Registry mapping users/resources to policies.
   - Shared clock/time source for deterministic testing.
   - Thread-safe per-key state handling.

4. **Implementation Strategy**  
   - Start with Fixed Window policy.
   - Add Token Bucket.
   - Integrate both into composite `QuotaManager`.

5. **Testing & Validation**  
   - Walk through acceptance test cases.
   - Use mock time to validate window resets and refills.

---

## ✅ Evaluation Rubric

| Skill Area           | Strong Signal                                       | Mixed                  | Concern                                  |
|----------------------|-----------------------------------------------------|------------------------|------------------------------------------|
| Requirements         | Asks about multi-policy evaluation, concurrency     | Minor clarifications   | No questions; misinterprets requirements |
| Design               | Introduces policy interface, registry, time source  | Some coupling          | Hard-coded logic, no modifiability       |
| Concurrency          | Uses per-key locks, discusses thread safety         | Mentions but vague     | Ignores thread safety entirely           |
| Correctness          | Handles reset, refill, combined enforcement         | Small bug quickly fixed| Fundamental semantic errors              |
| Extensibility        | Discusses sliding windows, distributed stores       | High-level             | No thought about future needs            |
| Testing              | Provides deterministic tests with mock time         | Basic manual testing   | No tests or reliance on sleep            |

---

## ❓ Follow-up Question Bank

### Algorithm Trade-offs
- **Fixed Window vs Token Bucket vs Sliding Window?**  
  Discuss pros/cons: simplicity vs burst handling vs accuracy.

### Concurrency
- **Where can race conditions occur?**  
  Shared counters/tokens; need per-key locking.
- **How to make code safe under load?**  
  Fine-grained locks, atomic updates, lock striping.

### Distributed Enforcement
- **How to scale beyond one node?**  
  Use Redis (INCR/TTL or Lua), centralized rate limiter service, consensus-backed counters.

### Clock Skew
- **Behavior under unsynchronized clocks?**  
  Incorrect window alignment/refill calculations. Mitigation: monotonic clocks, central time source, tolerance windows.

### Memory & Eviction
- **How to bound memory?**  
  TTL on keys, scheduled cleanup, LRU eviction, per-policy idle timeout.

### Testing
- **How to test timing deterministically?**  
  Inject `TimeProvider` and use mock time in tests.

### Metrics & Monitoring
- **What metrics would you expose?**  
  Allowed/denied counts, tokens remaining, per-key QPS, policy hits, latency.

All follow-up questions from the prompt are covered above.

---

## 🧑‍🏫 Coaching Tips

- Encourage sketching state transitions for both policies.
- Suggest starting with a single policy, then generalizing via interfaces.
- If candidates use `Thread.sleep`, steer them toward dependency-injected clocks.
- Highlight edge cases: boundary times, capacity exhaustion, multiple users.

---

## 📝 Whiteboard Prompt

> “Design a quota manager that enforces per-user and per-resource rate limits. Support fixed window counting and token bucket limits. Requests should be allowed only if all relevant policies permit them. Discuss concurrency, scalability, and how you would test time-dependent behavior.”

---

This guide ensures interviews are thorough, consistent, and aligned with the expectations laid out in the problem statement.


