# Rate Limiter / Quota Management Library

A modular Java library that enforces per-user and per-resource quotas through configurable policies. The implementation mirrors production-ready patterns: clean separation of concerns, thread-safe in-memory storage, pluggable policies (Fixed Window Counter & Token Bucket), and thorough documentation for interview prep.

## 🚀 Highlights

- `allowRequest(userId, resourceId, nowMillis)` API with strict semantics.
- Supports **Fixed Window Counter** and **Token Bucket** policies out of the box.
- Composite enforcement: evaluates user-level and resource-level policies; rejects if any denies.
- Thread-safe in-memory storage using `ConcurrentHashMap` with per-key locks.
- Deterministic unit tests covering acceptance scenarios and edge cases.
- Extensive inline comments and structured documentation (`ARCHITECTURE.md`, `INTERVIEW_GUIDE.md`, `INTERVIEW_QUESTIONS.md`, `QUICK_START.md`, `START_HERE.md`).
- Ready-to-run demo/test harness via `./run.sh`.

## 🧩 Component Overview

| Component                            | Responsibility                                                                  |
|--------------------------------------|---------------------------------------------------------------------------------|
| `TimeProvider`                       | Abstraction for current time (enables deterministic tests).                     |
| `SystemTimeProvider`                 | Production-ready implementation using `System.currentTimeMillis()`.             |
| `RateLimitPolicy`                    | Strategy interface representing different limiting algorithms.                  |
| `FixedWindowPolicy`                  | Simple counter with window reset semantics.                                     |
| `TokenBucketPolicy`                  | Burst-friendly policy with refill logic.                                        |
| `PolicyRegistry`                     | Stores policy assignments per user/resource.                                     |
| `QuotaManager`                       | Facade implementing `allowRequest` by evaluating relevant policies.             |
| `RateLimiterDemo`                    | Console demo walking through acceptance scenarios.                              |
| `RateLimiterTest`                    | Deterministic unit tests validating policy behavior and combinations.           |

## ✅ Acceptance Criteria Coverage

- Fixed window counter per (user, resource) pair with window boundaries.
- Token bucket policy enforcing capacity and refill rate.
- Combined evaluation: requests allowed only when all policies grant access.
- Multi-user isolation; per-key counters do not bleed across identities.
- Complexity analysis provided in `ARCHITECTURE.md`.
- Tests showcase allowed, denied, reset, and burst/refill behaviors.

## 🧗 Next Steps

1. Review `START_HERE.md` for onboarding guidance.
2. Execute `./run.sh` to compile and run demos/tests.
3. Dive into `ARCHITECTURE.md` for diagrams and complexity notes.
4. Prep interviews using `INTERVIEW_QUESTIONS.md` + `INTERVIEW_GUIDE.md`.

Guard your APIs confidently! 🔒


