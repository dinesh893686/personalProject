# Start Here – Parking Lot System

Welcome! This guide shows you how to navigate the project, understand the key ideas, and extend the solution confidently.

---

## 1. Read in Order

1. **README.md** – High-level overview and feature highlights.
2. **ARCHITECTURE.md** – Visual diagrams and data-flow deep dives.
3. **QUICK_START.md** – Step-by-step instructions to compile and run the demo.
4. **INTERVIEW_QUESTIONS.md** – Detailed Q&A (answers every provided follow-up question).
5. **INTERVIEW_GUIDE.md** – How to evaluate or coach someone using this project.

---

## 2. Run the Demo

```
cd /Users/dineshs/Desktop/personalProject/ParkingLotSystem
./run.sh
```

Watch the console output to correlate requirements with actual behavior.

---

## 3. Explore the Code

- Start with `ParkingLot.java` to understand coordination logic.
- Inspect `ParkingSlot.java` to see guard clauses that protect state.
- Review `ParkingLotDemo.java` to map scenarios to test cases.

---

## 4. Practice Interview Prompts

- Use `INTERVIEW_QUESTIONS.md` as a bank of questions and answers.
- Refer to `INTERVIEW_GUIDE.md` for scoring rubrics, coaching tips, and whiteboard prompts.

---

## 5. Suggested Enhancements

1. **Dynamic Pricing** – Replace flat fees with a strategy interface.
2. **Reservations** – Add ability to reserve slots ahead of arrival.
3. **Real-Time Dashboard** – Expose availability via WebSocket or REST.
4. **Persistence** – Back tickets and floors with a relational database.
5. **EV Charging Support** – Create `VehicleType.ELECTRIC_CAR` with charger metadata.

---

## 6. Troubleshooting Checklist

- Re-run `javac *.java` after edits.
- Use `printStatus()` to inspect floor-by-floor state.
- Validate ticket ids during tests with `activeTickets` map (log statements provided).

---

## 7. Ready for Interviews

By the end of this sequence you can:
- Explain object-oriented design choices.
- Walk through slot allocation flows confidently.
- Answer all supplied follow-up questions with depth.
- Propose meaningful extensions with trade-off analysis.

Good luck and enjoy building parking solutions! 🚘


