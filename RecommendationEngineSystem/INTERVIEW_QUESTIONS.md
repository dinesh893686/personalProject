# 🎤 Interview Questions – Product Recommendation Engine

## 📚 Table of Contents
1. [Basic Questions](#basic-questions)
2. [Intermediate Questions](#intermediate-questions)
3. [Advanced Questions](#advanced-questions)
4. [System Design Questions](#system-design-questions)
5. [Follow-up Questions from Prompt](#follow-up-questions-from-prompt)
6. [Coding Challenges](#coding-challenges)

---

## Basic Questions

### Q1: What data structure did you use to store co-purchase information?
**Answer:** A `Map<String, List<String>>` (or `Map<String, Set<String>>`). Keys are product IDs, values are lists of frequently co-purchased products. Map lookup provides O(1) access to related products.

### Q2: How do you avoid recommending items the user already purchased?
**Answer:** Convert the purchased list into a `Set<String>` and filter out any candidate recommendation contained in the set before ranking.

### Q3: How do you handle duplicate recommendations across multiple purchased products?
**Answer:** Use a frequency counter (`Map<String, Integer>`) inside the strategy. Each occurrence increments the count; final scores reflect aggregated frequencies.

### Q4: How do you break ties when two products share the same score?
**Answer:** Sort by frequency descending, then lexicographically ascending using the product ID. This guarantees deterministic output.

---

## Intermediate Questions

### Q5: What is the time complexity of generating recommendations?
**Answer:** `O(total_k + r log r)` where `total_k` is the total number of co-purchase entries for the purchased products, and `r` is the number of unique recommendation candidates. Sorting dominates when `r` is large.

### Q6: How would you optimize the aggregation step for large input?
**Answer:** Stream processing with `Map.merge`, use primitive counters, and avoid redundant list traversals. In a distributed context, use combiners to pre-aggregate before shuffling.

### Q7: How does your design ensure deterministic recommendations?
**Answer:** No randomness, pure functions, explicit sorting with a deterministic comparator, and filtering ordered by final sorted list.

### Q8: How would you handle products missing in the co-purchase data?
**Answer:** Treat missing products as having zero recommendations. The data source returns an empty list; the engine returns an empty recommendation list gracefully.

---

## Advanced Questions

### Q9: How would you add a popularity-weighted ranking?
**Answer:** Implement a new `RecommendationStrategy` that multiplies frequency counts by a global popularity score (e.g., product sales). Inject this strategy into the engine without modifying the engine itself.

### Q10: How can caching improve performance?
**Answer:** Cache recommendations keyed by `(purchasedProductsSet, topN)` or precompute top co-purchases per product. Use a decorator around the engine to store results in-memory or in Redis.

### Q11: How would you load data from a persistence layer?
**Answer:** Create a `FileBackedCoPurchaseDataSource` or `DatabaseCoPurchaseDataSource` implementing `CoPurchaseDataSource`. Load data lazily or via streaming to minimize memory usage.

### Q12: How would you evaluate recommendation quality?
**Answer:** Introduce offline metrics (precision@k, recall@k, MAP). Compare recommended items against ground-truth user sessions or hold-out data.

---

## System Design Questions

### Q13: Describe how you would scale this engine for millions of products.
**Answer:** Partition data by product ID, use distributed key-value stores (Redis, DynamoDB), pre-compute top-k results, and leverage MapReduce/Spark for offline aggregation. For online requests, use cached top co-purchases or approximate nearest neighbors.

### Q14: How do you handle cold-start products with no co-purchase data?
**Answer:** Fallback strategies: global best sellers, category-level co-purchases, or content-based similarity using product metadata.

### Q15: How would you expose this as a service?
**Answer:** Build a REST API (Spring Boot) with endpoints like `/recommendations`. Inject the engine and use dependency inversion for data sources/strategies.

### Q16: How do you ensure low latency under heavy load?
**Answer:** Cache popular query results, use asynchronous prefetching, employ read replicas for data sources, and keep data structures in-memory with lock-free reads.

---

## Follow-up Questions from Prompt

### Design Reasoning
- **Why choose the current data structure?** Map + lists offer O(1) access and simple iteration; extendable to compressed/inverted indices for large datasets.
- **Handling large datasets?** Use sharding, streaming ingestion, or store co-purchases in a graph/NoSQL database.

### Algorithmic Thinking
- **Time complexity?** `O(total_k + r log r)` as outlined above.
- **Optimizing aggregation?** Use primitive counters, avoid re-sorting, leverage heaps if topN is small (`O(r log N)`).

### Extensibility
- **Integrate new strategies?** Implement `RecommendationStrategy`, inject into engine (Strategy Pattern).
- **RecommendationEngine interface?** Define interface with `List<String> recommend(List<String> purchased, int topN)` allowing multiple implementations.

### Patterns & Modularity
- **Strategy Pattern usage?** Enables swapping scoring algorithms without modifying engine code.
- **Production modules?** Data loaders, scoring strategies, evaluation suite, API layer, caching decorators.

### Edge Handling
- **Missing products?** Return empty results; no exceptions.
- **Avoid circular recs?** Filtering purchased items + dedup handles loops like A→B→A.

### Testability
- **Unit tests?** Deterministic tests verifying filtering, aggregation, ordering, missing data handling. Provided in `RecommendationEngineTest`.

All follow-up questions from the problem statement are answered explicitly above.

---

## Coding Challenges

1. Implement a weighted strategy combining frequency and product popularity.
2. Add an LRU cache for recommendation results.
3. Load co-purchase data from JSON/CSV files at startup.
4. Calculate precision@k or recall@k using dummy user sessions.
5. Expose the engine via REST and add tracing/metrics for latency monitoring.

Use these to deepen understanding or to extend the project during interviews.


