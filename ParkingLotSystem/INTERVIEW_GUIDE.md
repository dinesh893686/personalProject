# 🅿️ Parking Lot Interview Guide

## 📋 Quick Interview Cheat Sheet

**Prompt:** *"Design and implement a parking lot management system that handles multi-floor assignments, vehicle-type constraints, tickets, and revenue tracking."*

### Recommended Interview Flow
1. **Clarify Requirements**
   - Vehicle types? (CAR, BIKE, TRUCK, any future additions?)
   - How many floors/spots? Are they heterogeneous?
   - Allocation rule? (Nearest floor + lowest slot number)
   - Pricing? Flat fee vs dynamic?
   - Concurrency expectations?
2. **Define Core Entities**
   - Vehicle, VehicleType, ParkingSlot, ParkingFloor, ParkingTicket, ParkingLot
3. **Choose Data Structures**
   - Priority queues per vehicle type for nearest-slot allocation
   - Maps for tickets and availability counts
4. **Walk Through API Contracts**
   - `parkVehicle`, `unparkVehicle`, `getAvailableSlots`, `getTotalRevenue`
5. **Discuss Extensions**
   - Reservations, EV charging, dynamic pricing, persistence layer

---

## ❓ Questions You Should Ask (Before Coding)

1. **"How should the system pick a slot?"** → Clarify nearest-slot policy (floor, then slot).
2. **"Are floors heterogeneous?"** → Understand that each slot has its own compatible type.
3. **"Do we need to track revenue?"** → Confirm flat fees per vehicle type.
4. **"Should we handle concurrency?"** → Yes, assume multiple threads can park/unpark simultaneously.
5. **"What happens when no slot is available?"** → Reject request (fail fast) with a clear error.
6. **"Do users need a ticket or just a slot id?"** → They expect a ticket identifier for retrieval.

Asking these questions shows product thinking and ensures your implementation matches expectations.

---

## 🧠 Points to Emphasize During Explanation

- **Object-Oriented Design**: Clean separation between value objects (`Vehicle`, `ParkingTicket`) and manager (`ParkingLot`).
- **Data Structures**: `PriorityQueue` ensures nearest-slot allocation without scanning all floors each time.
- **Thread Safety**: Synchronizing `ParkingLot` methods keeps state consistent; mention future upgrades (ReadWriteLock) if granularity needed.
- **Extensibility**: Enum-driven `VehicleType` allows new categories with minimal change; mention adding strategies for pricing/allocation.
- **Error Handling**: Fail fast when capacity is exhausted; guard against double assignment with slot-level checks.

---

## 📝 Evaluation Rubric

| Skill | Strong Signal | Neutral | Concern |
|-------|---------------|---------|---------|
| Requirements Gathering | Asked about floors, slot types, pricing, tickets | Missed one key area | Jumped into coding without questions |
| Design Quality | Clear class diagram, responsibilities well-defined | Some coupling but workable | Monolithic God-class or anemic models |
| Data Structures | Priority queues/maps justified | Generic lists/arrays without rationale | Inefficient linear scans, no ordering |
| Concurrency | Recognizes need for synchronization | Mentions but doesn’t implement | Ignores or misunderstands thread safety |
| Extensibility | Provides thoughtful future enhancements | Mentions only obvious ideas | Cannot see beyond current requirements |

---

## 🔥 Follow-up Question Bank (with Talking Points)

### Design & Patterns
- **Q:** Which design pattern did you use?
  - **A:** Combines Object Pool style slot reuse with Facade pattern (`ParkingLot`) exposing simple APIs. Comparable slots implement Strategy-lite ordering.
- **Q:** How would you make the pool a Singleton accessible across services?
  - **A:** Use the initialization-on-demand holder idiom or enum singleton wrapping `ParkingLot`, ensuring thread-safe lazy initialization.

### Concurrency
- **Q:** How do you ensure no two threads get the same slot?
  - **A:** `parkVehicle` is synchronized; it removes the slot from the priority queue before assignment. Slot-level guard throws if double-assigned.
- **Q:** What happens if a thread never unparks a vehicle?
  - **A:** The ticket remains active and the slot stays occupied. Detect leaks by tracking ticket age, or enforce expirations/audits.

### Extensibility
- **Q:** How would you add dynamic resizing of the lot?
  - **A:** Provide admin operations to add/remove slots: update floors, adjust totals, and reheapify the respective vehicle-type queue.
- **Q:** How can you track waiters for debugging?
  - **A:** Maintain counters for rejected requests per vehicle type; log timestamps when allocation fails.

### Trade-offs
- **Q:** Blocking vs non-blocking requests?
  - **A:** Current design fails fast for clarity. Blocking queues would complicate fairness but could be added for reservation/queueing needs.
- **Q:** Strategies when the lot is full?
  - **A:** Options include waitlist queues (FIFO), dynamic pricing to discourage parking, or real-time updates to downstream services for rerouting.

---

## 🧑‍🏫 Coaching Tips

- Encourage candidates to sketch a class diagram early.
- Probe understanding of `PriorityQueue`—why not just `List`?
- Ask them to walk through scenario logs from `ParkingLotDemo` to ensure conceptual alignment.
- Challenge them to consider persistence or distributed deployments.

---

## 📚 Ready-Made Whiteboard Prompt

> "Design a parking lot system with multiple floors and slots of different sizes. Support parking/unparking, ticketing, availability checks, and revenue tracking. Allocate the nearest matching slot. Discuss how you would extend it for EV charging stations and reservations."

---

Use this guide to run a structured, fair, and insightful interview session. Every supplied follow-up question from the problem statement is covered above—double-checked for completeness.


