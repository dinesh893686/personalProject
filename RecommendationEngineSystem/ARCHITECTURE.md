# 🧠 Recommendation Engine Architecture

## 📝 Quick Summary
- I store co-purchase data in a simple `Map<String, List<String>>` so fetching related items is O(1).
- Scoring uses a frequency strategy that returns `Map<String, Double>`; doubles keep the door open for weighted strategies later.
- After filtering out purchased items, I sort once by score desc and id asc, keeping the output deterministic without extra data structures.
- Tests mirror each acceptance case and add tie-break plus missing-product coverage for confidence.

## 📊 Visual Overview

```
┌────────────────────────────────────────────────────────────────────────┐
│                           RecommendationEngine                         │
│                                                                        │
│  ┌───────────────────────────┐         ┌────────────────────────────┐  │
│  │ CoPurchaseDataSource      │         │ RecommendationStrategy     │  │
│  │ (e.g., InMemory)          │         │ (Frequency-Based by default│  │
│  │ ┌──────────────┐          │         │  ┌──────────────────────┐  │  │
│  │ │Map<Product,  │          │         │  │scoreRecommendations()│  │  │
│  │ │ List<Product>│          │         │  └──────────────────────┘  │  │
│  │ └──────────────┘          │         └────────────────────────────┘  │
│  └───────────────────────────┘                    │                    │
│                    │                               │ scores            │
│                    │ lookups                       ▼                    │
│        ┌───────────────────────────────┐   ┌───────────────────────┐    │
│        │ Aggregate + Filter Purchased  │   │ Rank + Truncate Top N │    │
│        └───────────────────────────────┘   └───────────────────────┘    │
│                                                                        │
└────────────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Request Flow

1. **Single Product Recommendation**  
   `getRecommendationsForProduct("A")` → Data source lookup → returns `["B", "C"]`.

2. **Multi-Product Recommendation**
   ```
   purchased = ["A", "B"], topN = 3
   → Fetch co-purchases for each product
   → Aggregate counts: {B:1, C:2, A:1, D:1}
   → Remove already purchased {A, B}
   → Sorted list: [("C",2), ("D",1)]
   → Return ["C", "D"]
   ```

3. **Deterministic Ordering**  
   - Primary key: frequency (descending).  
   - Secondary key: product id lexicographically (ascending).  
   Ensures consistent recommendations across runs.

---

## 🧱 Data Structures

- `Map<String, List<String>>` for co-purchase adjacency lists.
- `Map<String, Integer>` (or `Map<String, Double>`) for aggregated scores within the strategy.
- `Set<String>` for purchased item filtering.
- `List<Map.Entry<String, Double>>` used in sorting pipeline.

---

## 🧠 Strategy Pattern

- `RecommendationStrategy` defines `Map<String, Double> scoreRecommendations(List<String> purchasedProducts, CoPurchaseDataSource dataSource)`.
- Concrete implementations:
  - `FrequencyBasedRecommendationStrategy` (default) counts occurrences.
  - Future: `PopularityWeightedStrategy`, `TimeDecayStrategy`, etc.
- The engine is agnostic to scoring internals, enabling plug-and-play strategies.

---

## 🧮 Complexity

| Operation                                    | Complexity | Notes                                           |
|----------------------------------------------|------------|-------------------------------------------------|
| Single-product lookup                        | O(k)       | k = number of products in the co-purchase list. |
| Multi-product recommendation (m products)    | O(total_k + r log r) | total_k = combined co-purchase size, r = candidates after filtering. Sorting dominates for large r. |
| Frequency-based scoring                      | O(total_k) | Single pass to aggregate counts.                |

---

## 🔐 Determinism & Purity

- Engine holds no mutable global state.
- Recommendations depend solely on inputs (co-purchase map, purchased list, topN).
- Sorting uses stable comparator ensuring identical inputs yield identical outputs.

---

## 🛠️ Extensibility Hooks

- **Data Source**: Implement `CoPurchaseDataSource` to load data from files, databases, or APIs.
- **Strategy**: Implement new scoring strategies and pass them into the engine constructor.
- **Caching**: Wrap `RecommendationEngine` with a decorator that caches recommended lists keyed by `(purchasedProducts, topN)`.
- **Evaluation**: Add modules to compute precision/recall metrics by comparing recommendations to hold-out datasets.

---

## 🧪 Test Mapping

| Scenario                                              | Location                                  |
|-------------------------------------------------------|-------------------------------------------|
| Acceptance Test Case 1 (sample input)                 | `RecommendationEngineTest#testCase1()`    |
| Acceptance Test Case 2                                | `RecommendationEngineTest#testCase2()`    |
| Acceptance Test Case 3 (edge case, disjoint clusters) | `RecommendationEngineTest#testCase3()`    |
| Deterministic ordering & tie-break verification       | `RecommendationEngineTest#testDeterministicOrdering()` |
| Missing product handling                              | `RecommendationEngineTest#testMissingProductGracefully()` |

---

## 📦 Class Summary

- `CoPurchaseDataSource` (interface)
- `InMemoryCoPurchaseDataSource` (thread-safe implementation)
- `RecommendationStrategy` (interface)
- `FrequencyBasedRecommendationStrategy`
- `RecommendationEngine`
- `RecommendationEngineDemo`
- `RecommendationEngineTest`

Each class is heavily documented to act as an interview-ready reference.


