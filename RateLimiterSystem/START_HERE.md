# Start Here – Rate Limiter System

Get productive quickly with the quota management solution by following this structured path.

---

## 1. Documentation Order
1. `README.md` – Big-picture overview.
2. `ARCHITECTURE.md` – Core flows, policy interplay, complexity analysis.
3. `QUICK_START.md` – Build/run instructions.
4. `INTERVIEW_QUESTIONS.md` – Exhaustive Q&A covering every follow-up in the prompt.
5. `INTERVIEW_GUIDE.md` – Evaluation rubric and facilitation tips.

---

## 2. Execute Demo & Tests
```
cd /Users/dineshs/Desktop/personalProject/RateLimiterSystem
./run.sh
```

The script compiles all sources and runs both demo and test harnesses.

---

## 3. Code Overview
- `QuotaManager` – Entry point exposing `allowRequest`.
- `RateLimitPolicy` hierarchy – Encapsulates algorithm-specific logic (Fixed Window, Token Bucket).
- `PolicyRegistry` – Keeps track of user/resource policy assignments.
- `RateLimiterTest` – Deterministic tests you can run after each change.

---

## 4. Interview Preparation
- Practice answering questions from `INTERVIEW_QUESTIONS.md`.
- Use `INTERVIEW_GUIDE.md` to lead whiteboard discussions or mock interviews.
- Reference diagrams in `ARCHITECTURE.md` when explaining flows.

---

## 5. Suggested Enhancements
1. Add per-key TTL eviction to reclaim idle entries.
2. Implement distributed storage (e.g., Redis) via a strategy or DAO layer.
3. Introduce sliding-window policy for finer granularity.
4. Expose metrics (allowed/denied counts, queue depth).
5. Provide REST facade with dependency injection for policies.

---

## 6. Troubleshooting Checklist
- Ensure `javac`/`java` run inside `src` or use `-cp src`.
- For deterministic tests, use `MockTimeProvider` rather than system clock.
- Use per-key locks to avoid global contention when extending functionality.

---

You’re ready to enforce reliable rate limits—happy throttling! ⏱️


