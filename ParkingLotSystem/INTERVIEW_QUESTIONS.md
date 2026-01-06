# 🎤 Interview Questions – Parking Lot System

## 📚 Table of Contents
1. [Basic Questions](#basic-questions)
2. [Intermediate Questions](#intermediate-questions)
3. [Advanced Questions](#advanced-questions)
4. [System Design Questions](#system-design-questions)
5. [Follow-up Questions from Prompt](#follow-up-questions-from-prompt)
6. [Coding Challenges](#coding-challenges)

---

## Basic Questions

### Q1: What entities did you model in the parking lot system?
**Answer:** Vehicle, VehicleType, ParkingSlot, ParkingFloor, ParkingTicket, ParkingLot. This separation gives each concept a single responsibility and simplifies testing.

### Q2: How does the system decide which slot to assign?
**Answer:** Each vehicle type has a dedicated `PriorityQueue<ParkingSlot>` ordered by floor number and slot number. Polling the queue returns the nearest compatible slot in O(log n).

### Q3: What happens if no slot is available for a vehicle type?
**Answer:** `parkVehicle` fails fast with an `IllegalStateException` explaining that the lot is full for that type. This mirrors the prompt’s expectation to reject parking requests when full.

### Q4: How do you represent different vehicle categories?
**Answer:** `VehicleType` enum (BIKE, CAR, TRUCK) carries compatibility metadata and the flat parking fee, enabling extensibility by adding new constants.

---

## Intermediate Questions

### Q5: How do you ensure slot allocation is deterministic?
**Answer:** Priority queues compare first by floor, then by slot number. Combined with synchronized access, two threads cannot reorder assignments.

### Q6: How is ticket information stored and retrieved?
**Answer:** Active tickets reside in a `Map<String, ParkingTicket>` keyed by `ticketId`, providing O(1) lookups during `unparkVehicle`.

### Q7: How is revenue tracked?
**Answer:** `ParkingLot` maintains an integer accumulator. Each successful `unparkVehicle` adds the flat fee derived from the associated `VehicleType`.

### Q8: How do you keep track of available slots per vehicle type?
**Answer:** The size of each priority queue reflects current availability. `getAvailableSlots` returns `queue.size()` in O(1).

---

## Advanced Questions

### Q9: How would you support dynamic pricing?
**Answer:** Introduce a `PricingStrategy` interface and store a strategy map per `VehicleType`. `unparkVehicle` consults the strategy instead of a fixed enum fee.

### Q10: How would you persist tickets across restarts?
**Answer:** Store tickets and slot states in a database (e.g., transactional tables). On startup, reconstruct queues by reading active records.

### Q11: How would you expose this as a REST API?
**Answer:** Wrap `ParkingLot` in a controller layer (Spring Boot/Dropwizard). Use DTOs for requests and responses, ensuring thread-safe singleton `ParkingLot` instance.

### Q12: How would you add reservation support?
**Answer:** Introduce a reservation map keyed by slot or ticket. Before polling the queue, check for reserved slots and mark them unavailable to walk-ins.

---

## System Design Questions

### Q13: Describe the flow when a car enters and parks.
**Answer:**
1. Front gate scans vehicle type and calls `parkVehicle`.
2. Parking lot polls the relevant queue for a slot (O(log n)).
3. Slot is marked occupied, ticket generated, returned to the driver.
4. Active ticket stored for future reference.

### Q14: How would you scale this for multiple entrances?
**Answer:** Use a distributed coordination mechanism (e.g., database transactions or Redis locks) around slot queues. Alternatively, partition floors by entrance to minimize contention.

### Q15: How do you handle concurrent access in a distributed setup?
**Answer:** Replace in-memory queues with durable structures (database rows with optimistic locking). Each entrance server would operate on shared state via transactional updates.

### Q16: How would you integrate with external billing?
**Answer:** Emit domain events (e.g., via Kafka) when `unparkVehicle` collects fees. Billing service consumes events and processes payments/receipts.

---

## Follow-up Questions from Prompt

### Design & Patterns
- **Which design pattern did you use?** Object-oriented domain model orchestrated by a Facade (`ParkingLot`). Slot reuse parallels an Object Pool pattern.
- **How would you make this a Singleton accessible across services?** Wrap `ParkingLot` in a holder class using the initialization-on-demand holder idiom or enum singleton, exposing a static `getInstance()`.

### Concurrency
- **How do you ensure no two threads get the same slot?** `parkVehicle` synchronized method removes the slot from the queue before assignment; guard clauses in `ParkingSlot` throw on double assignment.
- **What happens if a thread never releases a connection (slot)?** The ticket and slot remain active. Mitigate by tracking ticket age, implementing watchdogs, or idle timeout policies.

### Extensibility
- **How would you add support for dynamically resizing the pool (lot)?** Provide admin APIs to add/remove slots: update floor lists, adjust totals, and push changes into queues while holding the same synchronization lock.
- **How can you track the total number of waiters for debugging?** Maintain counters for failed allocations per vehicle type, log timestamps, or introduce a waitlist queue to capture pending requests.

### Trade-offs
- **Pros/cons of blocking vs non-blocking requests?** Blocking ensures fairness but can cause head-of-line blocking; non-blocking (current approach) provides immediate feedback but offers no waitlist. Choice depends on UX expectations.
- **Strategies when the pool/lot is full?** Options: waitlist with FIFO ordering, dynamic pricing to reduce demand, expand capacity (add floors), or redirect vehicles to partner lots via notifications.

All follow-up questions from the problem statement are explicitly addressed above.

---

## Coding Challenges

1. **Add Electric Vehicle Support** – Create `VehicleType.ELECTRIC_CAR`, extend `ParkingSlot` with charger metadata, update queues.
2. **Implement Reservations** – Allow pre-booking by holding slots for a time window; expire reservations automatically.
3. **Introduce Dynamic Pricing** – Implement time-based pricing strategies (weekday vs weekend, peak vs off-peak).
4. **Analytics Dashboard** – Expose real-time availability via REST/GraphQL; push updates through WebSockets.
5. **Persistence Layer** – Migrate in-memory state to a relational database with ACID guarantees.

Use these challenges to deepen understanding or evaluate candidates beyond the baseline requirements.


