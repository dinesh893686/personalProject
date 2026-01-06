# Quick Start – Task Scheduler

Follow these steps to run the task scheduler in minutes.

---

## ✅ Prerequisites
- Java 17+ (macOS Sonoma already includes an appropriate JDK).
- Terminal using `/bin/zsh`.

---

## 1. Navigate to the Project
```
cd /Users/dineshs/Desktop/personalProject/TaskSchedulerSystem
```

---

## 2. Compile Sources
```
cd src
javac *.java
```

---

## 3. Run Demo & Tests
```
java TaskSchedulerDemo
java TaskSchedulerTest
```

- Demo prints sample execution orders.
- Tests use Java assertions (run with `-ea` for strict checking) and validate dependency + priority behavior.

---

## 4. One-Step Script
```
cd ..
./run.sh
```

The script recompiles and executes demo/tests automatically. Allow execution with `chmod +x run.sh` if needed.

---

## 5. Documentation Map
- `README.md` – Overview.
- `ARCHITECTURE.md` – Flows, data structures, complexity.
- `INTERVIEW_GUIDE.md` – Interview facilitation hints.
- `INTERVIEW_QUESTIONS.md` – Detailed Q&A covering all follow-ups.
- `START_HERE.md` – Orientation and enhancement ideas.

---

## 🔧 Troubleshooting
- **`javac: command not found`** – Install Command Line Tools (`xcode-select --install`) or another JDK.
- **`Error: Could not find or load main class`** – Run `java` from the `src` directory or use `java -cp src TaskSchedulerDemo`.
- **Permission denied for run.sh** – `chmod +x run.sh`.

---

Happy scheduling! 🕒


