# Start Here – Task Scheduler

Quick orientation for the task scheduler project.

---

## 1. Read in This Order
1. `README.md` – Overview and highlights.
2. `ARCHITECTURE.md` – Flow diagrams, data structures, complexity.
3. `QUICK_START.md` – Compile/run instructions.
4. `INTERVIEW_QUESTIONS.md` – Q&A bank covering all follow-up prompts.
5. `INTERVIEW_GUIDE.md` – Interview facilitation and evaluation rubric.

---

## 2. Run Demo & Tests
```
cd /Users/dineshs/Desktop/personalProject/TaskSchedulerSystem
./run.sh
```

---

## 3. Explore the Code
- `Task.java` – Immutable data model for tasks.
- `TaskScheduler.java` – Core scheduling logic (topological sort + priority queue).
- `TaskSchedulerDemo.java` – Shows sample executions.
- `TaskSchedulerTest.java` – Assertion-based tests for correct ordering and cycle detection.

---

## 4. Interview Prep
- Use `INTERVIEW_QUESTIONS.md` to practice explaining algorithms, complexity, and extensions.
- Follow `INTERVIEW_GUIDE.md` for whiteboard prompts and evaluation points.

---

## 5. Suggested Enhancements
1. Add pause/resume capability by storing partially executed tasks.
2. Implement alternate prioritization strategies (e.g., earliest deadline first).
3. Persist task graphs to disk or load from JSON.
4. Add metrics or logging for monitoring long-running schedulers.

---

Enjoy orchestrating priority-aware dependencies! ✅


