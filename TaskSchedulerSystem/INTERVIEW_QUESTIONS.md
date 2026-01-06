# 🎤 Interview Questions – Task Scheduler

## 📚 Table of Contents
1. [Basic Questions](#basic-questions)
2. [Intermediate Questions](#intermediate-questions)
3. [Advanced Questions](#advanced-questions)
4. [System Design Questions](#system-design-questions)
5. [Follow-up Questions from Prompt](#follow-up-questions-from-prompt)
6. [Coding Challenges](#coding-challenges)

---

## Basic Questions

### Q1: What data structures are needed to respect dependencies?
**Answer:** An adjacency list (dependency → dependents) and an indegree map (task → number of prerequisites). Together they enable topological ordering.

### Q2: How do you ensure dependencies execute before dependents?
**Answer:** Only enqueue tasks whose indegree is zero (no unmet dependencies). When a task finishes, decrement dependents’ indegrees, and enqueue them when they reach zero.

### Q3: How do you pick the next task among those ready?
**Answer:** Use a max-priority queue ordered by task priority (and by id for tie-breaking). Polling always returns the highest priority ready task.

### Q4: What happens if there’s a cycle?
**Answer:** Eventually the priority queue becomes empty while tasks remain unprocessed. We detect this and throw an exception, signaling invalid input.

---

## Intermediate Questions

### Q5: What is the time complexity?
**Answer:** Building the graph is `O(V + E)`. Each queue operation costs `log V`, and there are `V` inserts + `V` polls, so the overall runtime is `O((V + E) log V)`.

### Q6: How do you ensure determinism?
**Answer:** The priority queue comparator ties on task id, providing consistent ordering even when priorities match.

### Q7: How do you validate input?
**Answer:** Ensure every dependency id exists; optionally deduplicate dependency lists before processing.

### Q8: Can you handle tasks with no dependencies?
**Answer:** Yes—indegree zero tasks enter the queue immediately and execute first according to priority.

---

## Advanced Questions

### Q9: How would you add pause/resume support?
**Answer:** Maintain task execution state externally (e.g., `RUNNING`, `PAUSED`). When paused, reinsert the task into the priority queue with its remaining priority or a separate paused queue; resume by reactivating it.

### Q10: How to support deadline scheduling?
**Answer:** Swap the priority comparator for one that considers deadlines (earliest deadline first) or combine weightings in a custom strategy.

### Q11: How to parallelize execution?
**Answer:** Use a thread pool pulling tasks from the priority queue; guard the queue with synchronization and ensure dependents only enqueue once indegree hits zero.

### Q12: How to persist scheduling state?
**Answer:** Serialize the task graph, indegree counts, and queue contents to durable storage (DB, JSON, etc.). On restart, reload and resume the scheduling loop.

---

## System Design Questions

### Q13: How would you scale scheduling across multiple nodes?
**Answer:** Partition tasks by ownership or use a central coordination service (e.g., Zookeeper, Redis) to manage the priority queue and indegrees. Workers fetch ready tasks via distributed locks.

### Q14: How to monitor the scheduler?
**Answer:** Emit metrics: queue size, tasks completed, tasks waiting, cycle detection events, average wait time.

### Q15: How to handle dynamic task insertions?
**Answer:** Update the graph and indegree structures at runtime; if new task has zero indegree, push to queue immediately.

### Q16: How to guard against invalid dependency references?
**Answer:** Validate upfront—throw `IllegalArgumentException` if a dependency id isn’t present. Optionally use schema validation before constructing the graph.

---

## Follow-up Questions from Prompt

- **Execute tasks in dependency order?** → Use topological sort (Kahn’s algorithm) with indegree map.
- **Among available tasks, execute highest priority first?** → Priority queue keyed by priority desc.
- **Support pausing/resuming (bonus)?** → Add task state machine and a mechanism to requeue paused tasks.
- **Clean, modular code?** → Separation into `Task`, `TaskScheduler`, demo/testing layers.

---

## Coding Challenges

1. Implement pause/resume: track task state, allow preemption, and requeue paused tasks.
2. Add deadline-aware scheduling: combine priority with deadline or lateness penalties.
3. Provide REST API for submitting tasks and retrieving execution order/history.
4. Integrate persistence so the scheduler can recover after crashes.
5. Introduce weighted priorities or multi-queue scheduling policies for SLA enforcement.

Use these challenges to extend the project or test deeper understanding during interviews.


