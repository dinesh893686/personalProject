# 🎯 Recommendation Engine Interview Guide

Use this guide to run structured interviews, evaluate candidates, and coach them through the product recommendation problem.

---

## 🧭 Interview Flow

1. **Prompt**  
   > “Design and implement a simple product recommendation engine using co-purchase data. Given the products a user bought, return the top N related products.”

2. **Requirement Clarification**  
   Encourage candidates to ask:
   - How is co-purchase data provided? (Map/list pairs)
   - Should already purchased items be excluded? (Yes)
   - How are ties broken? (Lexicographically)
   - Is ordering important? (Deterministic, frequency desc)
   - Input size? Need to think about scalability?

3. **Design Outline**  
   - Data ingestion module (map of product → co-purchases).
   - Recommendation engine orchestrating the flow.
   - Strategy for scoring/ranking (Strategy Pattern).
   - Optional caching/persistence layers as enhancements.

4. **Implementation**  
   - Start with frequency counting.
   - Remove duplicates/purchased items.
   - Sort and limit to top N.

5. **Testing & Validation**  
   - Run through acceptance test cases.
   - Discuss edge cases (missing product, empty co-purchase list).

---

## ✅ Evaluation Rubric

| Skill Area              | Strong Signal                                              | Mixed                    | Concern                                  |
|-------------------------|------------------------------------------------------------|--------------------------|------------------------------------------|
| Requirement Gathering   | Asks about exclusions, tie-breakers, N, determinism        | Misses one nuance        | Dives into coding blindly                |
| Data Structures         | Uses maps, sets, and priority queues thoughtfully          | Works but suboptimal     | Inefficient linear scans everywhere      |
| Modularity              | Separates data source, strategy, engine cleanly            | Some mixing of concerns  | Monolithic function with global state    |
| Correctness             | Handles duplicates, missing products, tie-breakers         | Minor bug fixable quickly| Misses exclusion or inconsistent output  |
| Extensibility           | Proposes Strategy Pattern, caching, alternate data loads   | Vague future ideas       | No thought given to future requirements  |
| Testing                 | Provides unit tests for cases, edge handling               | Manual testing only      | No validation; relies on luck            |

---

## ❓ Follow-up Question Bank

### Design Reasoning
- **Why maps for co-purchase data?** → O(1) lookups, sparse relationships.
- **Handling large datasets?** → Stream processing, inverted indices, distributed stores.

### Algorithmic Thinking
- **Time complexity?** → `O(total_k + r log r)`; discuss dominance.
- **Optimizing aggregation?** → Use counters, avoid repeated sorting, incremental updates.

### Extensibility
- **Pluggable scoring?** → Strategy interface; DI for swapping strategies.
- **RecommendationEngine interface?** → Create interface and multiple impls (frequency-based, ML-based).

### Patterns & Modularity
- **Why Strategy/Factory?** → Swap scoring logic without changing engine.
- **Production modules?** → Data loaders, cache decorators, evaluation service.

### Edge Handling
- **Missing products?** → Return empty list gracefully.
- **Circular recommendations?** → Filtering purchased items + deduping handles loops.

### Testability
- **Unit tests?** → Provide deterministic tests with known data; no randomness.

---

## 🧑‍🏫 Coaching Tips

- Prompt candidates to write helper functions (e.g., `aggregateScores`, `filterExisting`).
- Encourage building from single-product to multi-product logic.
- If stuck on sorting, remind them about tie-breaker requirement.
- Suggest using an interface for strategies once baseline logic works.

---

## 📝 Whiteboard Prompt (Ready-to-Use)

> “Given co-purchase data (product → frequently bought together list) and the items a customer purchased, design a recommendation engine that returns the top N additional products. Exclude already purchased items, break ties lexicographically, and discuss how you’d extend the solution with new ranking strategies or data sources.”

---

## ✅ Coverage Note

Every follow-up topic from the problem statement is addressed explicitly here and in `INTERVIEW_QUESTIONS.md`, ensuring nothing is missed during interviews.


