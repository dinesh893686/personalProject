# Quick Start – Parking Lot Management System

This guide helps you compile, run, and explore the parking lot simulator within minutes.

---

## ✅ Prerequisites
- Java 17+ (tested with the system JDK bundled on macOS Sonoma)
- Terminal access (instructions assume `/bin/zsh`)

---

## 1. Clone or Navigate
```
cd /Users/dineshs/Desktop/personalProject/ParkingLotSystem
```

---

## 2. Compile Sources
```
cd src
javac *.java
```

- Produces `.class` files alongside the sources.
- Re-run when you modify any `.java` file.

---

## 3. Run the Demo Harness
```
java ParkingLotDemo
```

You will see three scenarios run sequentially:
1. Basic parking/unparking
2. Multi-floor allocation
3. Revenue tracking

Each scenario prints the expected log lines as specified in the requirements.

---

## 4. Execute Convenience Script (Optional)
```
cd ..
./run.sh
```

- The script compiles all sources and launches `ParkingLotDemo` automatically.
- On first use, grant execute permissions with `chmod +x run.sh`.

---

## 5. Explore the Codebase
- `README.md` – Overview and feature summary
- `ARCHITECTURE.md` – Visual diagrams, flows, and data-structure rationale
- `INTERVIEW_GUIDE.md` – Ideal prompts, evaluation criteria, coaching tips
- `INTERVIEW_QUESTIONS.md` – Detailed Q&A covering all supplied follow-up questions
- `START_HERE.md` – Suggested learning path and extension ideas

---

## 🔧 Troubleshooting
- **`javac` not found** – Install Xcode Command Line Tools (`xcode-select --install`) or a JDK.
- **Class not found** – Confirm you ran `java` from the `src` directory or use `java -cp src ParkingLotDemo` from the project root.
- **Permission denied for run.sh** – Run `chmod +x run.sh` once.
- **Unexpected behavior** – Recompile (`javac *.java`) to ensure latest changes are applied.

---

Happy parking! 🚘


