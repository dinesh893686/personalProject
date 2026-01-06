# Product Recommendation Engine

A modular Java implementation of a co-purchase powered recommendation engine. The system ingests co-purchase mappings, aggregates related products for a shopper, ranks them deterministically, and returns the top *N* suggestions after filtering out already purchased items.

## 🚀 Highlights

- Frequency-based ranking with deterministic tie-breaking.
- Clean separation between **data source**, **scoring strategy**, and **engine orchestration**.
- Pluggable strategies via the Strategy pattern (frequency strategy included, more can be added).
- Comprehensive inline comments for clarity.
- Companion documentation (`ARCHITECTURE.md`, `INTERVIEW_GUIDE.md`, `INTERVIEW_QUESTIONS.md`, `QUICK_START.md`, `START_HERE.md`) mirroring the connection pool knowledge base.
- Self-contained demo and unit-style tests without external dependencies.

## 🧩 Component Overview

| Component                                   | Responsibility                                                                     |
|---------------------------------------------|------------------------------------------------------------------------------------|
| `CoPurchaseDataSource`                      | Abstraction over co-purchase lookups.                                              |
| `InMemoryCoPurchaseDataSource`              | Map-backed, thread-safe data source used in the demo and tests.                    |
| `RecommendationStrategy`                    | Strategy interface for scoring and ranking logic.                                  |
| `FrequencyBasedRecommendationStrategy`      | Default strategy counting co-purchase frequency and breaking ties lexicographically.|
| `RecommendationEngine`                      | Facade that orchestrates data retrieval, scoring, filtering, and ranking.          |
| `RecommendationEngineDemo`                  | CLI-style entry point demonstrating the engine with the provided scenarios.        |
| `RecommendationEngineTest`                  | Deterministic unit tests covering acceptance cases and edge handling.              |

## ✅ Acceptance Criteria Coverage

- `getRecommendationsForProduct(productId)` exposes single-product lookups.
- `recommend(purchasedProducts, topN)` aggregates and returns ranked recommendations excl. purchased items.
- Sorting uses frequency desc + product id asc (tie-breaker) and truncates to *N*.
- No global state; engine is instantiated with explicit dependencies.
- Tests validate sample scenarios and edge cases.

## 🧗 Next Steps

1. Read `START_HERE.md` for a guided onboarding path.
2. Run `./run.sh` to compile and execute the demo/tests.
3. Explore `ARCHITECTURE.md` for diagrams and design rationale.
4. Drill interview prep using `INTERVIEW_QUESTIONS.md` and `INTERVIEW_GUIDE.md`.

Enjoy exploring personalized recommendations! 💡


