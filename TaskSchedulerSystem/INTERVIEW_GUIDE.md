# 🎯 Task Scheduler Interview Guide

Use this guide to conduct interviews or prepare yourself while discussing the dependency + priority scheduler.

---

## 🧭 Interview Flow

1. **Prompt**  
   > “Design a scheduler that executes tasks in dependency order and, among available tasks, runs the highest priority first.”

2. **Clarify Requirements**  
   Candidates should ask about:
   - Are dependencies guaranteed acyclic? (Expect “no, detect cycles.”)
   - How are priorities defined? (Higher number = higher priority.)
   - Tie-breaking expectations? (Lexicographic or deterministic.)
   - Should invalid inputs throw, ignore, or skip? (Throw on cycles/missing tasks.)
   - Bonus: support pause/resume?

3. **Design Outline**  
   - Build a graph (adjacency list) + indegree counts from task definitions.
   - Use modified topological sort with a max-priority queue.
   - Process available tasks, update indegrees on dependents.
   - Handle cycles gracefully (no ready tasks but tasks remain).

4. **Implementation Discussion**  
   - Complexity, data structures, determinism.
   - Handling invalid references, duplicate dependencies.

5. **Testing & Verification**  
   - Linear chain, branching graph, priority ties, cycle detection, disconnected tasks.

---

## ✅ Evaluation Rubric

| Skill Area            | Strong Signal                                              | Mixed                    | Concern                                   |
|-----------------------|------------------------------------------------------------|--------------------------|-------------------------------------------|
| Requirement Gathering | Asks about priorities, cycles, tie-breaking                | Misses one nuance        | No questions; misinterprets prompt        |
| Algorithm Design      | Describes topological sort + priority queue clearly        | Some confusion           | Proposes naive method ignoring dependencies |
| Data Structures       | Chooses adjacency list, indegree map, heap appropriately   | Works but suboptimal     | Uses brute force scanning each iteration  |
| Correctness           | Handles cycles, ties, missing dependencies                 | Minor bug fixable        | Fails to respect dependencies/priority    |
| Extensibility         | Mentions strategies for pause/resume or alternate policies | High-level only          | No thought about future requirements      |
| Testing               | Suggests concrete graph cases, cycle detection             | Basic tests only         | No testing strategy                       |

---

## ❓ Follow-up Question Bank

### Design & OOP
- Why adjacency list + indegree map instead of scanning dependencies each time?
- How would you support multiple priority schemes (e.g., earliest deadline first)?

### Algorithmic Thinking
- What is the time complexity? → O((V + E) log V).
- How do you detect cycles? → If queue empty before all tasks are processed.

### Extensibility
- How to pause/resume tasks mid-execution? → Store state and re-add to queue.
- How to schedule across machines? → Distribute graph, use coordination service (Zookeeper, etc.).

### Patterns & Modularity
- Can you wrap scheduling policy in a Strategy Pattern?
- How would you design interfaces for pluggable task executors?

### Edge Handling
- What if a task references a dependency that doesn’t exist? → Validate and throw.
- How to avoid duplicate dependencies? → Normalize input (set).

### Testability
- Outline unit tests for: linear chain, fork-join graph, same priority ties, cycle detection.

---

## 🧑‍🏫 Coaching Tips

- If candidate struggles, hint at topological sort (Kahn’s algorithm) and ask how they’d inject priority.
- Encourage them to sketch DAGs and walk through the queue behavior step by step.
- For performance discussion, compare scanning vs priority queue.

---

## 📝 Whiteboard Prompt

> “Given tasks with integer priorities and dependency lists, produce the execution order that respects dependencies and prefers higher priorities when multiple tasks are ready. Discuss how you’d detect cycles and extend the design to pause/resume tasks.”

---

This guide covers every follow-up from the original problem statement, ensuring consistent interviews and solid preparation.

