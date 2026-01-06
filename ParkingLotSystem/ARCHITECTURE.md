# 🏗️ Parking Lot System Architecture

## 📝 Quick Summary
- I use one `PriorityQueue` per vehicle type so the nearest slot (lowest floor, lowest slot number) pops first without scanning everything.
- `ParkingLot` takes a slot from the queue, marks it occupied, issues a ticket, and re-queues it after `unpark`, which also adds revenue.
- Guards inside `ParkingSlot` stop accidental double assignment or double release.
- The demo scenarios match the problem statement: basic parking/unparking, multi-floor allocation, and revenue tracking.

## 📊 Visual Overview

```
┌──────────────────────────────────────────────────────────────────────────┐
│                           PARKING LOT FACADE                             │
│                                                                          │
│   ┌─────────────────────────┐       ┌─────────────────────────────────┐  │
│   │VehicleType -> Queue Map │       │ Active Ticket Registry (Map)   │  │
│   │ ┌───────┐  ┌───────┐    │       │  TICKET-1 → Ticket/Slot/Vehicle │  │
│   │ │BIKE PQ│  │CAR PQ │∙∙∙ │       │  TICKET-2 → ...                 │  │
│   │ └─▲─▲─▲─┘  └─▲─▲─▲─┘    │       └─────────────────────────────────┘  │
│   │   │ │ │      │ │ │      │                                           │
│   └───┼─┼─┼──────┼─┼─┼──────┘                                           │
│       │ │ │      │ │ │                                                  │
│   ┌───▼─▼─▼──┐┌──▼─▼─▼──┐                                               │
│   │Floor 1   ││Floor 2   │  ...                                          │
│   │ Slot 1 B ││ Slot 1 C │                                               │
│   │ Slot 2 C ││ Slot 2 T │                                               │
│   └──────────┘└──────────┘                                               │
│                                                                          │
│   Revenue Counter (int)          Ticket Sequence (AtomicInteger)        │
└──────────────────────────────────────────────────────────────────────────┘
```

---

## 🔄 Request Flow

### Scenario 1 – Parking a Vehicle (Slot Available)

```
Client                ParkingLot              VehicleType Queue           Slot
   │ parkVehicle()        │                           │                     │
   ├─────────────────────>│                           │                     │
   │                      │ poll()                    │                     │
   │                      ├──────────────────────────>│                     │
   │                      │◄──────────────────────────┤  Slot F1-S1 (BIKE)  │
   │                      │ assignVehicle(vehicle)    │                     │
   │                      │                           │ occupied            │
   │◄─────────────────────┤ issue ticket TICKET-1     │                     │
   │ Ticket returned      │                           │                     │
```

Time: O(log n) due to priority queue extraction.

### Scenario 2 – Unparking and Revenue Collection

```
Client               ParkingLot             Ticket Map              Queue
   │ unparkVehicle()     │                        │                     │
   ├────────────────────>│ lookup ticket          │                     │
   │                     ├───────────────────────>│ TICKET-1            │
   │                     │◄───────────────────────┤ Ticket found        │
   │                     │ vacate slot            │                     │
   │                     │ offer(slot)            ├────────────────────>│
   │                     │ add fee (VehicleType)  │                     │
   │◄────────────────────┤ return Vehicle         │                     │
```

Time: O(log n) for returning slot to queue.

### Scenario 3 – Allocation Failure

```
Client → parkVehicle(vehicleType=TRUCK)
ParkingLot detects queue empty and no spare slot → throw IllegalStateException
Client is informed immediately (fail-fast behaviour).
```

---

## 🧱 Data Structures

- **`PriorityQueue<ParkingSlot>` per `VehicleType`** – Ensures nearest slot (lowest floor, then slot number) is always selected first.
- **`EnumMap<VehicleType, PriorityQueue<ParkingSlot>>`** – Lightweight, type-safe registry of queues.
- **`Map<String, ParkingTicket>`** – Tracks active tickets enabling O(1) retrieve on exit.
- **`EnumMap<VehicleType, Integer>` totals** – Maintains aggregate slot counts for reporting.
- **`AtomicInteger` ticketSequence** – Generates unique ticket ids in a thread-safe manner.

---

## 🧠 Thread Safety Strategy

- All externally visible mutating operations (`parkVehicle`, `unparkVehicle`, `printStatus`, `getAvailableSlots`, `getTotalRevenue`) are synchronized on the `ParkingLot` instance.
- `PriorityQueue` operations occur inside synchronized blocks, preventing lost slots or duplicate assignments.
- Idempotent guard clauses in `ParkingSlot.assignVehicle` and `ParkingSlot.vacate` throw immediately if inconsistent usage is detected.

---

## 📈 Complexity

| Operation          | Complexity | Notes |
|--------------------|------------|-------|
| `parkVehicle`      | O(log n)   | Priority queue poll when slot available |
| `unparkVehicle`    | O(log n)   | Priority queue offer |
| `getAvailableSlots`| O(1)       | Queue size lookup |
| `getTotalRevenue`  | O(1)       | Cached integer |
| `printStatus`      | O(total slots)`| Iterates floors/slots; used for diagnostics |

---

## 🧭 Extensibility Hooks

- **Dynamic Pricing** – Move `parkingFee` from `VehicleType` into a `PricingStrategy` interface for runtime adjustments.
- **Electric Vehicle Support** – Extend `ParkingSlot` with capability flags and register EV-specific queues.
- **Reservation System** – Layer a reservation map atop existing queues by tagging slots before assignment.
- **Idle Slot Analytics** – Track last vacate timestamp within `ParkingSlot` for utilization reporting.

---

## 🧪 Test Case Mapping

| Requirement Scenario | Implementation Entry Point                      |
|----------------------|--------------------------------------------------|
| Basic parking/unparking | `ParkingLotDemo.scenario1BasicParkingAndUnparking()` |
| Multi-floor allocation  | `ParkingLotDemo.scenario2MultiFloorParking()`        |
| Revenue tracking        | `ParkingLotDemo.scenario3RevenueTracking()`          |

---

## 📝 Key Classes Overview

- **`Vehicle`** – Immutable value object.
- **`VehicleType`** – Enum carrying pricing metadata.
- **`ParkingSlot`** – Comparable slot with guard clauses.
- **`ParkingFloor`** – Aggregate for slot lists.
- **`ParkingTicket`** – Immutable ticket linking vehicle-slot-time.
- **`ParkingLot`** – Thread-safe application service.
- **`ParkingLotDemo`** – Driver class orchestrating scripted scenarios.


