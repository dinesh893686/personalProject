# 🧠 Task Scheduler Architecture

## 📝 Quick Summary
- Task dependencies form a directed graph; we perform a topological sort variant.
- We push ready tasks (no remaining dependencies) into a max-priority queue ordered by priority desc, then task id asc for determinism.
- Every time we execute a task, we decrement indegrees of its dependents; when a dependent becomes ready, we add it to the queue.
- If tasks remain but the queue is empty, the graph has a cycle and we throw.
- Demo/test harnesses cover sequential, priority, and cycle scenarios.

---

## 📊 Visual Overview

```
┌────────────────────────────────────────────────────────────────────┐
│                              TaskScheduler                         │
│                                                                    │
│  ┌──────────────┐    ┌────────────────┐    ┌────────────────────┐  │
│  │ Task Graph   │    │ In-degree Map  │    │ Priority Queue     │  │
│  │ dependency→dep│    │ taskId → count │    │ available tasks    │  │
│  └──────┬───────┘    └───────┬────────┘    └─────────▲──────────┘  │
│         │                    │                         │             │
│         │ buildGraph()       │ countDeps()             │ poll highest│
│         ▼                    ▼                         │ priority    │
│   Enqueue ready tasks → Priority Queue → Execute → Update dependents │
│                                                                    │
└────────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Execution Flow

1. Build adjacency list and indegree map from task definitions.
2. Add all tasks with indegree 0 into a max-priority queue.
3. Repeatedly:
   - Pop the highest-priority task from the queue.
   - Append to execution order.
   - For each dependent task: decrement indegree; if it hits 0, push into the queue.
4. If execution order size is less than total task count at the end → cycle detected → throw `IllegalStateException`.

---

## 🧱 Data Structures

- `Map<String, Task>` – Task lookup by id.
- `Map<String, List<String>>` – Adjacency list (dependency → dependents).
- `Map<String, Integer>` – Indegree counts.
- `PriorityQueue<Task>` – Max-heap (priority desc, id asc).

---

## 🧮 Complexity

| Operation                         | Complexity | Notes                               |
|-----------------------------------|------------|-------------------------------------|
| Building graph & indegrees        | O(V + E)   | V = tasks, E = dependency edges     |
| Scheduling (topological traversal)| O((V + E) log V) | Each priority queue op is log V |

---

## 🔐 Determinism & Safety

- Priority queue comparator ties on task id to guarantee stable ordering across runs.
- Immutable `Task` records once constructed.
- Cycle detection ensures clients don’t get partial schedules.

---

## 🧠 Extensibility Hooks

- Swap comparator or introduce a `SchedulingStrategy` interface for different policies.
- Add pausing/resuming by storing partially executed tasks and re-queuing them.
- Layer in persistence or distributed communication for cluster-aware scheduling.

---

## 🧪 Test Mapping

| Scenario                            | Test Method                                         |
|------------------------------------|-----------------------------------------------------|
| Simple linear dependencies         | `TaskSchedulerTest#testSimpleChain()`               |
| Priority tie and lexicographic order | `TaskSchedulerTest#testPriorityTieBreak()`         |
| Complex graph with branching        | `TaskSchedulerTest#testComplexGraph()`              |
| Cycle detection                     | `TaskSchedulerTest#testCycleDetection()`            |

---

## 📦 Class Summary

- `Task` – Immutable task definition (id, priority, dependsOn).
- `TaskScheduler` – Core algorithm returning ordered task ids.
- `TaskSchedulerDemo` – Console scenarios.
- `TaskSchedulerTest` – Assertion-based unit tests.


