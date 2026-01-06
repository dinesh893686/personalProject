# Quick Start – Rate Limiter / Quota Manager

This guide helps you build and run the rate limiter project in minutes.

---

## ✅ Prerequisites
- Java 17+ (macOS Sonoma satisfied).
- `/bin/zsh` terminal access.

---

## 1. Navigate to the Project
```
cd /Users/dineshs/Desktop/personalProject/RateLimiterSystem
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
java RateLimiterDemo
java RateLimiterTest
```

- `RateLimiterDemo` prints walkthroughs of the acceptance scenarios.
- `RateLimiterTest` executes deterministic unit tests using assertions (run with `-ea` to enforce).

---

## 4. One-Click Script
```
cd ..
./run.sh
```

This script recompiles sources and runs both the demo and tests automatically. Grant execution rights with `chmod +x run.sh` if needed.

---

## 5. Documentation Map
- `README.md` – Overview snapshot.
- `ARCHITECTURE.md` – Flow diagrams & complexity notes.
- `INTERVIEW_GUIDE.md` – Interview facilitation guide.
- `INTERVIEW_QUESTIONS.md` – Detailed Q&A covering all prompt follow-ups.
- `START_HERE.md` – Suggested onboarding sequence and enhancement ideas.

---

## 🔧 Troubleshooting
- **`javac: command not found`** – Install Command Line Tools (`xcode-select --install`) or a JDK.
- **`Error: Could not find or load main class`** – Ensure you run `java` from within `src`, or use `java -cp src RateLimiterDemo`.
- **Permission issues with run.sh** – Run `chmod +x run.sh`.

---

Rate-limiting made simple! 🚦


