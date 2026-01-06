# Quick Start – Product Recommendation Engine

Follow these steps to compile, run, and experiment with the recommendation engine in just a couple of minutes.

---

## ✅ Prerequisites
- Java 17 or newer (macOS Sonoma already ships with a compatible JDK).
- Terminal access (`/bin/zsh` as per system configuration).

---

## 1. Navigate to the Project
```
cd /Users/dineshs/Desktop/personalProject/RecommendationEngineSystem
```

---

## 2. Compile Sources
```
cd src
javac *.java
```

This command compiles all engine, strategy, and test classes into `.class` files in place.

---

## 3. Run the Demo & Tests
```
java RecommendationEngineDemo
java RecommendationEngineTest
```

- `RecommendationEngineDemo` prints walkthroughs of the provided scenarios.
- `RecommendationEngineTest` executes deterministic unit tests with assertions; any failure aborts with a descriptive message.

---

## 4. One-Command Convenience Script
```
cd ..
./run.sh
```

The script recompiles all sources and runs both the demo and tests. First use may require `chmod +x run.sh`.

---

## 5. Explore Documentation
- `README.md` – Overview & feature matrix.
- `ARCHITECTURE.md` – Visuals and deep-dive into flows and data structures.
- `INTERVIEW_GUIDE.md` – Interview facilitation guide.
- `INTERVIEW_QUESTIONS.md` – Comprehensive Q&A curated from the prompt.
- `START_HERE.md` – Recommended onboarding path and extension ideas.

---

## 🔧 Troubleshooting
- **`javac: command not found`** – Install Command Line Tools (`xcode-select --install`) or a standalone JDK.
- **`Error: Could not find or load main class`** – Ensure you run `java` from inside `src`, or use `java -cp src RecommendationEngineDemo` from the project root.
- **Permission denied for run.sh** – Run `chmod +x run.sh` once.

---

Happy recommending! 🎯


