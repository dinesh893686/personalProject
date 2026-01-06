# Task Scheduler with Priority and Dependencies

A Java implementation of a dependency-aware task scheduler that always executes available tasks in descending priority while honoring prerequisite relationships. The solution keeps the code modular, extensible, and interview-friendly, following the same documentation pattern as the other systems in this workspace.

## 🚀 Highlights

- Supports task execution order with dependency-first guarantee.
- Among ready tasks (no unmet dependencies), chooses the highest-priority task (ties broken lexicographically by id).
- Detects cyclic dependencies and reports them.
- Clean separation of concerns: data model (`Task`), scheduler core (`TaskScheduler`), entry points (demo/tests).
- Extensible design: Strategy interface keeps room for alternative prioritization or policies (pause/resume hooks can be added later).
- Comprehensive docs and test harness mirroring earlier projects.

## ✅ Acceptance Criteria Coverage

- Correct ordering respecting dependencies (topological sort variant).
- Priority-driven scheduling among available tasks (max-heap).
- Clean, modular, documented code with demos and unit tests.

## 🧗 Next Steps

1. Read `START_HERE.md` for a quick orientation.
2. Run `./run.sh` to compile and execute demo/tests.
3. Explore `ARCHITECTURE.md` for diagrams and complexity analysis.
4. Use `INTERVIEW_QUESTIONS.md` + `INTERVIEW_GUIDE.md` to prepare for interviews.

Enjoy orchestrating tasks! 🗂️


