# Why Composition for `spots: List<ParkingSpot>` in Level?

## Quick Answer

**Composition** is used because:
1. **ParkingSpot is a PART OF Level** - Spots physically exist on a floor
2. **Lifecycle Dependency** - If Level is destroyed, ParkingSpots are destroyed too
3. **Strong Ownership** - Level owns and controls its spots
4. **Cannot Exist Independently** - A ParkingSpot without a Level makes no sense

---

## Understanding Composition vs Aggregation vs Association

### Relationship Types:

```
Association (Weakest)
    ↓
Aggregation (Medium)
    ↓
Composition (Strongest)
```

### 1. **Association** (Uses)
- "A uses B"
- No ownership
- Independent lifecycles
- Example: `Person` uses `Library` (person can exist without library)

### 2. **Aggregation** (Has-a, Weak)
- "A has B"
- Weak ownership
- Independent lifecycles
- Child can exist without parent
- Example: `Department` has `Employee` (employee can transfer to another department)

### 3. **Composition** (Part-of, Strong)
- "A contains B"
- Strong ownership
- Dependent lifecycles
- Child cannot exist without parent
- Example: `Level` contains `ParkingSpot` (spot is part of the floor)

---

## Why Composition for Level → ParkingSpot?

### Real-World Reasoning:

```
Parking Lot Building
    └── Level 1 (Floor)
        ├── ParkingSpot 1 (part of floor)
        ├── ParkingSpot 2 (part of floor)
        └── ParkingSpot 3 (part of floor)
    └── Level 2 (Floor)
        ├── ParkingSpot 4 (part of floor)
        └── ParkingSpot 5 (part of floor)
```

**Key Points:**
1. **Physical Reality**: Spots are painted on the floor - they're physically part of it
2. **Cannot Move**: A spot on Level 1 cannot be moved to Level 2 (it's painted there)
3. **Destroy Together**: If you demolish Level 1, all its spots are gone
4. **No Independent Existence**: A spot number like "Spot 5" only makes sense when you know which level it's on

---

## Code Examples: Composition vs Aggregation

### ✅ Composition (Level → ParkingSpot)

```java
public class Level {
    private final List<ParkingSpot> spots;  // Composition
    
    public Level(int floorNo, int numSpots) {
        this.floorNo = floorNo;
        // Level CREATES its spots (strong ownership)
        this.spots = new ArrayList<>();
        for (int i = 0; i < numSpots; i++) {
            spots.add(new ParkingSpot(i, this));  // Spot knows its level
        }
    }
    
    // If Level is destroyed, spots are destroyed too
    // Spots cannot exist without Level
}

// Usage:
Level level1 = new Level(1, 10);  // Creates 10 spots
// level1 is destroyed → all 10 spots are destroyed too
```

**Characteristics:**
- ✅ Level **creates** its spots
- ✅ Spots are **destroyed** when Level is destroyed
- ✅ Spots **cannot exist** without Level
- ✅ Strong ownership

### ❌ Aggregation (If we used it incorrectly)

```java
// WRONG: This would be Aggregation
public class Level {
    private List<ParkingSpot> spots;  // Aggregation (wrong!)
    
    public void setSpots(List<ParkingSpot> spots) {
        this.spots = spots;  // Spots created elsewhere
    }
}

// Problem:
// - Spots can exist without Level
// - Spots can be moved between levels
// - No strong ownership
```

**Why this is wrong:**
- ❌ Spots can exist independently
- ❌ Spots can be moved (doesn't match reality)
- ❌ Weak ownership

---

## Significance of Using Composition

### 1. **Lifecycle Management**

```java
// When Level is created
Level level1 = new Level(1, 20);
// → Automatically creates 20 ParkingSpots
// → Spots are part of Level's lifecycle

// When Level is destroyed
level1 = null;  // or removed from parking lot
// → All 20 ParkingSpots are destroyed too
// → No orphaned spots
```

### 2. **Encapsulation & Ownership**

```java
public class Level {
    private final List<ParkingSpot> spots;  // Private - Level controls access
    
    // Level manages its spots
    public ParkingSpot getAvailableSpot(VehicleType type) {
        return spots.stream()
            .filter(spot -> spot.isFree() && spot.canFit(type))
            .findFirst()
            .orElse(null);
    }
    
    // Spots cannot be accessed/modified from outside Level
    // Level has full control
}
```

### 3. **Data Integrity**

```java
// Composition ensures:
// - Spot always knows which Level it belongs to
// - Cannot have a spot without a level
// - Cannot move spot to different level (immutable relationship)

public class ParkingSpot {
    private final Level level;  // Immutable reference
    private final int spotNumber;
    
    public ParkingSpot(int spotNumber, Level level) {
        this.level = level;  // Set once, never changes
        this.spotNumber = spotNumber;
    }
    
    // Spot cannot change its level (composition relationship)
}
```

### 4. **Memory Management**

```java
// When ParkingLot is destroyed:
ParkingLot lot = ParkingLot.getInstance(levels);
// ... use parking lot ...

// When lot is destroyed:
lot = null;
// → All Levels are destroyed
// → All ParkingSpots in those Levels are destroyed
// → Automatic cleanup, no memory leaks
```

---

## Comparison Table

| Aspect | Composition (✅ Correct) | Aggregation (❌ Wrong) |
|--------|-------------------------|----------------------|
| **Ownership** | Level owns spots | Level references spots |
| **Lifecycle** | Spots destroyed with Level | Spots can outlive Level |
| **Creation** | Level creates spots | Spots created elsewhere |
| **Independence** | Spots cannot exist alone | Spots can exist alone |
| **Real-world** | Spot is part of floor | Spot can move between floors |
| **Memory** | Automatic cleanup | Manual cleanup needed |

---

## Interview Talking Points

When asked "Why Composition?":

1. **"ParkingSpot is a part of Level"**
   - Spots are physically painted on the floor
   - They're an integral part of the level structure

2. **"Lifecycle Dependency"**
   - If Level is destroyed, all its spots are destroyed
   - Spots cannot exist without a Level

3. **"Strong Ownership"**
   - Level creates and manages its spots
   - Level controls access to spots
   - Spots cannot be moved to another level

4. **"Data Integrity"**
   - Ensures every spot belongs to exactly one level
   - Prevents orphaned spots
   - Maintains referential integrity

5. **"Memory Management"**
   - Automatic cleanup when Level is destroyed
   - No memory leaks from orphaned objects

---

## Real-World Analogy

**Composition (Level → ParkingSpot):**
- Like **Room → Wall**
- Walls are part of the room
- Destroy room → walls are destroyed
- Walls cannot exist without room

**Aggregation (If we used it):**
- Like **Department → Employee**
- Employee can exist without department
- Employee can move to another department
- Weak ownership

**For ParkingLot: Composition is correct!** ✅

---

## Code Implementation Example

```java
public class Level {
    private final int floorNo;
    private final List<ParkingSpot> spots;  // Composition
    
    // Constructor - Level creates its spots
    public Level(int floorNo, int numSpots) {
        this.floorNo = floorNo;
        this.spots = new ArrayList<>();
        
        // Level creates and owns its spots (Composition)
        for (int i = 1; i <= numSpots; i++) {
            spots.add(new ParkingSpot("L" + floorNo + "-S" + i, this));
        }
    }
    
    // Level manages its spots
    public ParkingSpot findAvailableSpot(VehicleType type) {
        return spots.stream()
            .filter(spot -> spot.isFree() && spot.canFit(type))
            .findFirst()
            .orElse(null);
    }
    
    // When Level is destroyed, spots are automatically destroyed
    // (Java garbage collection handles this)
}

public class ParkingSpot {
    private final String id;
    private final Level level;  // Immutable reference to parent
    private Vehicle parkedVehicle;
    private boolean isFree;
    
    // Spot is created by Level and knows its parent
    public ParkingSpot(String id, Level level) {
        this.id = id;
        this.level = level;  // Composition: spot belongs to level
        this.isFree = true;
    }
    
    // Spot cannot change its level (composition relationship)
    public Level getLevel() {
        return level;  // Read-only access
    }
}
```

---

## Key Takeaways

1. **Composition = "Part-of" relationship**
   - ParkingSpot is part of Level
   - Strong ownership, dependent lifecycle

2. **Why not Aggregation?**
   - Spots cannot exist independently
   - Spots cannot move between levels
   - Strong ownership needed

3. **Benefits:**
   - Automatic lifecycle management
   - Data integrity
   - Encapsulation
   - Memory safety

4. **Real-world match:**
   - Matches physical reality (spots are on floors)
   - Prevents logical errors (orphaned spots)

