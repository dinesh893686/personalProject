# Why if-else/switch Violates Open/Closed Principle

## The Open/Closed Principle (OCP)

**Definition**: Software entities (classes, modules, functions) should be:
- ✅ **OPEN for extension** - You can add new functionality
- ❌ **CLOSED for modification** - You should NOT change existing, working code

---

## ❌ BAD: Using if-else/switch (Violates OCP)

### Code Structure:
```java
public class ParkingLot {
    public ParkingSpot findSpot(Vehicle vehicle, String strategy) {
        if (strategy.equals("NEAREST")) {
            // 30 lines of code
            return nearestSpot;
        } else if (strategy.equals("CHEAPEST")) {
            // 30 lines of code
            return cheapestSpot;
        } else if (strategy.equals("HANDICAP_FIRST")) {
            // 30 lines of code
            return handicapSpot;
        }
        // ❌ To add new strategy, you MUST modify this method
    }
}
```

### Why This Violates OCP:

#### 1. **Must Modify Existing Code**
When you want to add a 4th strategy (e.g., "EV_CHARGING"), you have to:
- Open the `findSpot()` method
- Add a new `else-if` branch
- **Modify code that was already working** ❌

```java
// Month 1: Original code (works fine)
public ParkingSpot findSpot(...) {
    if (strategy.equals("NEAREST")) { ... }
    else if (strategy.equals("CHEAPEST")) { ... }
}

// Month 2: Customer wants "EV_CHARGING"
// ❌ You MUST modify the existing method
public ParkingSpot findSpot(...) {
    if (strategy.equals("NEAREST")) { ... }
    else if (strategy.equals("CHEAPEST")) { ... }
    else if (strategy.equals("EV_CHARGING")) { ... }  // ← MODIFICATION!
}
```

#### 2. **Risk of Breaking Existing Code**
Every time you modify `findSpot()`:
- You might accidentally break the "NEAREST" logic
- You might accidentally break the "CHEAPEST" logic
- You need to re-test ALL strategies, not just the new one

#### 3. **Violates "Closed for Modification"**
The class is **NOT closed** because you keep modifying it for every new feature.

---

## ✅ GOOD: Using Strategy Pattern (Follows OCP)

### Code Structure:
```java
// Interface (contract)
interface SpotAllocationStrategy {
    ParkingSpot findSpot(Vehicle vehicle, List<Level> levels);
}

// Strategy 1
class NearestSpotStrategy implements SpotAllocationStrategy {
    public ParkingSpot findSpot(...) { /* 30 lines */ }
}

// Strategy 2
class CheapestSpotStrategy implements SpotAllocationStrategy {
    public ParkingSpot findSpot(...) { /* 30 lines */ }
}

// ParkingLot - NEVER changes!
public class ParkingLot {
    private SpotAllocationStrategy strategy;
    
    public ParkingSpot findSpot(Vehicle vehicle, List<Level> levels) {
        // ✅ No if-else! Just delegates to strategy
        return strategy.findSpot(vehicle, levels);
    }
}
```

### Why This Follows OCP:

#### 1. **No Modification of Existing Code**
When you want to add a 4th strategy (e.g., "EV_CHARGING"):

```java
// Month 1: Original code
class NearestSpotStrategy { ... }
class CheapestSpotStrategy { ... }
class ParkingLot { ... }  // ← This class exists

// Month 2: Customer wants "EV_CHARGING"
// ✅ Create NEW class, NO modification to existing code
class EVChargingStrategy implements SpotAllocationStrategy {
    public ParkingSpot findSpot(...) { /* new code */ }
}

// ✅ ParkingLot class remains UNCHANGED
// ✅ NearestSpotStrategy remains UNCHANGED
// ✅ CheapestSpotStrategy remains UNCHANGED
```

#### 2. **Isolated Changes**
- Each strategy is in its own class
- Adding new strategy doesn't touch existing code
- If new strategy has a bug, it doesn't affect others

#### 3. **Follows "Closed for Modification"**
- `ParkingLot` class is **closed** - you never modify it
- But it's **open** - you can extend it with new strategies

---

## Real-World Timeline Comparison

### ❌ Without Strategy Pattern (if-else):

```
Month 1: findSpot() has 1 if statement
Month 2: findSpot() has 2 if-else statements  ← Modified
Month 3: findSpot() has 3 if-else statements  ← Modified again
Month 4: findSpot() has 4 if-else statements  ← Modified again
Month 5: findSpot() has 5 if-else statements  ← Modified again

Result: 
- Method keeps growing
- High risk of breaking existing code
- Hard to test (must test entire method)
- Hard to maintain
```

### ✅ With Strategy Pattern:

```
Month 1: ParkingLot + NearestSpotStrategy
Month 2: ParkingLot + NearestSpotStrategy + CheapestSpotStrategy  ← No changes to existing
Month 3: ParkingLot + NearestSpotStrategy + CheapestSpotStrategy + HandicapStrategy  ← No changes
Month 4: ParkingLot + NearestSpotStrategy + CheapestSpotStrategy + HandicapStrategy + EVStrategy  ← No changes

Result:
- ParkingLot never changes
- Each strategy is isolated
- Easy to test (test each strategy separately)
- Easy to maintain
```

---

## Key Takeaway

**Open/Closed Principle means:**
- ✅ **Open for extension**: Add new strategies by creating new classes
- ❌ **Closed for modification**: Don't modify `ParkingLot.findSpot()` method

**if-else/switch forces you to MODIFY existing code** → Violates OCP

**Strategy Pattern lets you EXTEND with new classes** → Follows OCP

