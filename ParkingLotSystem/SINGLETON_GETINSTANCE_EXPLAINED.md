# What is `getInstance()` in ParkingLot Singleton?

## Quick Answer

`getInstance()` is a **static method** that ensures only **ONE instance** of `ParkingLot` exists in your entire application. Every time you call it, you get the **same instance**.

---

## Why Singleton for ParkingLot?

From your design document:
```
Singleton → ParkingLot (only one instance globally)
```

**Real-world reasoning:**
- A parking lot is a **physical facility** - there's only ONE building
- All entry gates should access the **same** parking lot
- All exit gates should access the **same** parking lot
- All vehicles park in the **same** parking lot
- Revenue tracking should be in **one place**

---

## ❌ Problem WITHOUT Singleton

```java
// Without Singleton - anyone can create multiple instances

// Entry Gate 1 creates its own parking lot
ParkingLot lot1 = new ParkingLot(levels);
lot1.parkVehicle(car1);

// Entry Gate 2 creates ANOTHER parking lot (different instance!)
ParkingLot lot2 = new ParkingLot(levels);
lot2.parkVehicle(car2);

// Problem:
// - car1 is in lot1
// - car2 is in lot2
// - They're in DIFFERENT parking lots! ❌
// - Revenue is split between two instances
// - No way to check if lot1 is full when using lot2
```

**Result:** Chaos! Multiple parking lots, inconsistent state, lost revenue tracking.

---

## ✅ Solution WITH Singleton + `getInstance()`

```java
// With Singleton - only ONE instance exists

// Entry Gate 1
ParkingLot lot1 = ParkingLot.getInstance(levels);
lot1.parkVehicle(car1);

// Entry Gate 2 (different part of code, maybe different thread)
ParkingLot lot2 = ParkingLot.getInstance(levels);  // Returns SAME instance!
lot2.parkVehicle(car2);

// Both cars are in the SAME parking lot ✅
// lot1 == lot2  → TRUE (same object reference)
```

**Result:** One parking lot, consistent state, accurate revenue tracking.

---

## How `getInstance()` Works

### Step-by-Step Breakdown:

```java
public class ParkingLot {
    // Step 1: Private static instance (the ONE instance)
    private static ParkingLot instance;
    
    // Step 2: Private constructor (prevents "new ParkingLot()")
    private ParkingLot(List<Level> levels) {
        // Initialize parking lot
    }
    
    // Step 3: getInstance() - the magic method
    public static ParkingLot getInstance(List<Level> levels) {
        // First call: instance is null → create it
        if (instance == null) {
            instance = new ParkingLot(levels);
        }
        
        // Second call: instance exists → return it (don't create new)
        return instance;
    }
}
```

### Flow Diagram:

```
First Call:
  getInstance() 
    → instance == null? YES
    → Create new ParkingLot
    → Store in 'instance'
    → Return instance

Second Call:
  getInstance()
    → instance == null? NO (already exists!)
    → Skip creation
    → Return existing instance (same object)

Third Call:
  getInstance()
    → instance == null? NO
    → Return existing instance (same object)

... All subsequent calls return the SAME instance
```

---

## Real-World Usage Example

```java
// Application startup - initialize parking lot
List<Level> levels = createLevels();
ParkingLot parkingLot = ParkingLot.getInstance(levels);

// Entry Gate 1 (different class/thread)
public class EntryGate1 {
    public void processVehicle(Vehicle car) {
        // Gets the SAME instance
        ParkingLot lot = ParkingLot.getInstance(null);  // null because already initialized
        lot.parkVehicle(car);
    }
}

// Entry Gate 2 (different class/thread)
public class EntryGate2 {
    public void processVehicle(Vehicle car) {
        // Gets the SAME instance
        ParkingLot lot = ParkingLot.getInstance(null);
        lot.parkVehicle(car);
    }
}

// Exit Gate
public class ExitGate {
    public void processExit(String ticketId) {
        // Gets the SAME instance
        ParkingLot lot = ParkingLot.getInstance(null);
        lot.unparkVehicle(ticketId);
    }
}

// Revenue Report Service
public class RevenueService {
    public int getTotalRevenue() {
        // Gets the SAME instance
        ParkingLot lot = ParkingLot.getInstance(null);
        return lot.getTotalRevenue();  // Accurate total from all gates
    }
}
```

**Key Point:** All these different classes/threads get the **SAME** `ParkingLot` instance!

---

## Thread-Safe Version (For Multi-threaded Environments)

```java
public class ParkingLot {
    private static volatile ParkingLot instance;  // volatile for visibility
    
    private ParkingLot(List<Level> levels) {
        // Initialize
    }
    
    public static ParkingLot getInstance(List<Level> levels) {
        // Double-check locking pattern
        if (instance == null) {  // First check (fast path)
            synchronized (ParkingLot.class) {  // Lock for thread safety
                if (instance == null) {  // Second check (inside lock)
                    instance = new ParkingLot(levels);
                }
            }
        }
        return instance;
    }
}
```

**Why double-check?**
- First check: Avoid locking if instance already exists (performance)
- Synchronized block: Prevents multiple threads from creating instances simultaneously
- Second check: Ensures only one instance is created even if multiple threads pass first check

---

## Comparison: With vs Without `getInstance()`

### ❌ Without Singleton (Regular Class):
```java
ParkingLot lot1 = new ParkingLot(levels);  // Instance 1
ParkingLot lot2 = new ParkingLot(levels);  // Instance 2 (different!)
ParkingLot lot3 = new ParkingLot(levels);  // Instance 3 (different!)

// lot1 != lot2 != lot3  → All different objects
```

### ✅ With Singleton + `getInstance()`:
```java
ParkingLot lot1 = ParkingLot.getInstance(levels);  // Creates instance
ParkingLot lot2 = ParkingLot.getInstance(levels);  // Returns same instance
ParkingLot lot3 = ParkingLot.getInstance(levels);  // Returns same instance

// lot1 == lot2 == lot3  → All same object reference
```

---

## Key Takeaways

1. **`getInstance()` ensures only ONE instance exists**
   - First call creates it
   - Subsequent calls return the same instance

2. **Private constructor prevents direct instantiation**
   - Can't do: `new ParkingLot()` from outside
   - Must use: `ParkingLot.getInstance()`

3. **All parts of your application share the same instance**
   - Entry gates, exit gates, revenue service all use the same parking lot

4. **Thread-safe implementation needed for multi-threaded apps**
   - Use synchronized block or volatile keyword

5. **Perfect for resources that should be unique**
   - Parking lot, database connection, logger, configuration manager

---

## Interview Talking Points

When asked about `getInstance()`:

1. **"It's part of the Singleton pattern"**
   - Ensures only one instance of ParkingLot exists

2. **"Why Singleton for ParkingLot?"**
   - Physical facility - only one building
   - All gates need to access the same lot
   - Revenue tracking must be centralized

3. **"How does it work?"**
   - Private constructor prevents direct instantiation
   - Static method checks if instance exists
   - Creates if null, returns existing if not

4. **"Thread safety?"**
   - Use double-check locking pattern
   - Synchronized block prevents race conditions

