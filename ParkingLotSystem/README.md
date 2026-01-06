# Parking Lot Management System

An object-oriented, multi-floor parking lot simulator written in Java. The system allocates the nearest compatible slot, issues tickets, tracks availability and revenue, and provides rich instrumentation for demos and interviews.

## 🚗 Core Concepts

1. **Vehicle** – Immutable record containing registration number and type.
2. **VehicleType** – Enum that captures supported categories and their flat fees.
3. **ParkingSlot** – Typed slot that tracks occupancy and compatible vehicles.
4. **ParkingFloor** – Groups slots per floor while preserving ordering.
5. **ParkingTicket** – Immutable ticket linking vehicle, slot, issue time, and id.
6. **ParkingLot** – Thread-safe facade orchestrating allocation, release, and revenue tracking.
7. **ParkingLotDemo** – Console harness that walks through the provided test cases.

---

## 🧩 Architecture Summary

- Uses a `PriorityQueue` per `VehicleType` to ensure the nearest slot (lowest floor, then lowest slot number) is always allocated first.
- Maintains an `EnumMap` for slot totals and availability, keeping `O(1)` access for monitoring.
- Stores active tickets in a `HashMap` for constant-time lookup during exit.
- Synchronizes `parkVehicle`, `unparkVehicle`, and reporting methods to guarantee consistency under concurrent access.
- Encapsulates slot safety with guard clauses (`assignVehicle`, `vacate`) to prevent data corruption.

---

## ✨ Feature Highlights

- ✅ Nearest-slot allocation with deterministic ordering.
- ✅ Support for multiple floors and heterogeneous slot layouts.
- ✅ Ticket issuance with timestamps for auditability.
- ✅ Flat fee revenue tracking derived from vehicle types.
- ✅ Comprehensive status printer for debugging or demos.
- ✅ Scenario runner mirroring all acceptance-test flows.

---

## 💻 Usage Snapshot

```java
ParkingLot lot = new ParkingLot(List.of(
    buildFloor(1, VehicleType.BIKE, VehicleType.CAR),
    buildFloor(2, VehicleType.CAR, VehicleType.TRUCK)
));

ParkingTicket ticket = lot.parkVehicle(new Vehicle("MH01AA1111", VehicleType.CAR));
// ... driver leaves later ...
lot.unparkVehicle(ticket.getTicketId());

int carSlots = lot.getAvailableSlots(VehicleType.CAR);
int revenue = lot.getTotalRevenue();
```

---

## 🧪 Demo Scenarios

Run `ParkingLotDemo` to see:

1. **Basic Parking and Unparking** – Single-floor flow with slot availability updates.
2. **Multi-Floor Allocation** – Verifies nearest-slot selection across floors.
3. **Revenue Tracking** – Demonstrates fee calculation per vehicle type.

Each scenario prints detailed logs and concludes with a status report.

---

## 🧠 Interview Readiness

- Study `ARCHITECTURE.md` for diagrams and flow explanations.
- Use `INTERVIEW_QUESTIONS.md` to prep answers to basic, intermediate, advanced, and system-design questions (including the follow-ups provided).
- Review `INTERVIEW_GUIDE.md` for evaluation rubrics and candidate coaching tips.

---

## 🚀 Getting Started Quickly

1. Navigate to `ParkingLotSystem/src`.
2. Compile Java sources with `javac *.java`.
3. Run the demo via `java ParkingLotDemo`.
4. Optionally execute `./run.sh` from the project root to compile & run in one step.

Detailed instructions and troubleshooting tips are available in `QUICK_START.md`.


