# Vehicle Hierarchy & Factory Pattern Explained

## Overview of Lines 34-41

```
Vehicle (abstract) ───────────────┐
    ┌───────────────────────┐             │ Factory Pattern
    │ - license, type        │◄────────────┘
    │ + getType()            │
    └───────────────────────┘
          ▲         ▲         ▲
  Car extends   Bike extends   Truck extends
  Vehicle       Vehicle         Vehicle
```

This diagram shows:
1. **Abstract Vehicle class** (base class)
2. **Inheritance hierarchy** (Car, Bike, Truck extend Vehicle)
3. **Factory Pattern** (creates Vehicle instances)

---

## Part 1: Why Vehicle is Abstract?

### Abstract Class Definition:

```java
/**
 * Abstract Vehicle class - cannot be instantiated directly
 * Provides common structure for all vehicle types
 */
public abstract class Vehicle {
    protected String license;  // License plate number
    protected VehicleType type;  // Type of vehicle
    
    public Vehicle(String license, VehicleType type) {
        this.license = license;
        this.type = type;
    }
    
    // Abstract method - must be implemented by subclasses
    public abstract VehicleType getType();
    
    // Common method - shared by all vehicles
    public String getLicense() {
        return license;
    }
}
```

### Why Abstract?

1. **Cannot create generic "Vehicle"**
   - You can't park a "Vehicle" - it must be a Car, Bike, or Truck
   - Abstract prevents: `new Vehicle()` ❌

2. **Common structure for all vehicles**
   - All vehicles have license and type
   - Shared behavior and properties

3. **Forces subclasses to implement**
   - Each vehicle type must define its specific behavior
   - Ensures consistency

---

## Part 2: Inheritance Hierarchy

### The Three Vehicle Types:

```java
/**
 * Car - extends Vehicle
 */
public class Car extends Vehicle {
    public Car(String license) {
        super(license, VehicleType.CAR);
    }
    
    @Override
    public VehicleType getType() {
        return VehicleType.CAR;
    }
    
    // Car-specific methods
    public int getNumberOfDoors() {
        return 4;  // Example
    }
}

/**
 * Bike - extends Vehicle
 */
public class Bike extends Vehicle {
    public Bike(String license) {
        super(license, VehicleType.BIKE);
    }
    
    @Override
    public VehicleType getType() {
        return VehicleType.BIKE;
    }
    
    // Bike-specific methods
    public boolean hasSidecar() {
        return false;  // Example
    }
}

/**
 * Truck - extends Vehicle
 */
public class Truck extends Vehicle {
    public Truck(String license) {
        super(license, VehicleType.TRUCK);
    }
    
    @Override
    public VehicleType getType() {
        return VehicleType.TRUCK;
    }
    
    // Truck-specific methods
    public double getWeight() {
        return 5000.0;  // Example in kg
    }
}
```

### Why Inheritance?

1. **Polymorphism**
   ```java
   Vehicle vehicle1 = new Car("ABC123");
   Vehicle vehicle2 = new Bike("XYZ789");
   Vehicle vehicle3 = new Truck("DEF456");
   
   // All can be treated as Vehicle
   parkingLot.parkVehicle(vehicle1);
   parkingLot.parkVehicle(vehicle2);
   parkingLot.parkVehicle(vehicle3);
   ```

2. **Code Reuse**
   - Common properties (license, type) defined once
   - Common methods shared

3. **Extensibility**
   - Easy to add new vehicle types (e.g., Motorcycle, SUV)
   - Follows Open/Closed Principle

---

## Part 3: Factory Pattern

### What is Factory Pattern?

**Factory Pattern** creates objects without exposing the creation logic to the client.

### Why Factory Pattern for Vehicles?

**Problem without Factory:**
```java
// Client code needs to know which class to instantiate
Vehicle vehicle;
if (type.equals("CAR")) {
    vehicle = new Car(license);
} else if (type.equals("BIKE")) {
    vehicle = new Bike(license);
} else if (type.equals("TRUCK")) {
    vehicle = new Truck(license);
}
// ❌ Client code is tightly coupled to concrete classes
```

**Solution with Factory:**
```java
// Client code just asks for a vehicle
Vehicle vehicle = VehicleFactory.createVehicle(type, license);
// ✅ Client doesn't know about Car, Bike, Truck classes
```

### Factory Implementation:

```java
/**
 * VehicleFactory - Creates Vehicle instances based on type
 * 
 * Benefits:
 * 1. Encapsulates object creation logic
 * 2. Client doesn't need to know concrete classes
 * 3. Easy to add new vehicle types
 * 4. Single place to modify creation logic
 */
public class VehicleFactory {
    
    /**
     * Factory method - creates Vehicle based on type
     * 
     * @param type Vehicle type (CAR, BIKE, TRUCK)
     * @param license License plate number
     * @return Vehicle instance
     */
    public static Vehicle createVehicle(VehicleType type, String license) {
        switch (type) {
            case CAR:
                return new Car(license);
            case BIKE:
                return new Bike(license);
            case TRUCK:
                return new Truck(license);
            default:
                throw new IllegalArgumentException("Unknown vehicle type: " + type);
        }
    }
    
    /**
     * Alternative: Create from string input (e.g., from user input)
     */
    public static Vehicle createVehicle(String typeString, String license) {
        VehicleType type = VehicleType.valueOf(typeString.toUpperCase());
        return createVehicle(type, license);
    }
}
```

### Usage Example:

```java
// Entry Gate receives vehicle type and license
String vehicleType = "CAR";  // From user input or sensor
String license = "ABC123";

// Factory creates the appropriate vehicle
Vehicle vehicle = VehicleFactory.createVehicle(vehicleType, license);

// Park the vehicle (doesn't care if it's Car, Bike, or Truck)
parkingLot.parkVehicle(vehicle);
```

---

## Complete Flow Diagram

```
User Input: "CAR", "ABC123"
    ↓
VehicleFactory.createVehicle("CAR", "ABC123")
    ↓
Factory checks type → "CAR"
    ↓
Factory creates: new Car("ABC123")
    ↓
Returns: Vehicle (polymorphic reference)
    ↓
parkingLot.parkVehicle(vehicle)
    ↓
ParkingLot uses vehicle.getType() to find compatible spot
```

---

## Benefits of This Design

### 1. **Separation of Concerns**
- **Factory**: Handles object creation
- **Vehicle classes**: Handle vehicle-specific behavior
- **ParkingLot**: Uses vehicles without knowing concrete types

### 2. **Open/Closed Principle**
```java
// Adding new vehicle type (e.g., Motorcycle)
// ✅ No changes to ParkingLot
// ✅ No changes to existing Vehicle classes
// ✅ Only add: new Motorcycle class + update Factory

public class Motorcycle extends Vehicle {
    public Motorcycle(String license) {
        super(license, VehicleType.MOTORCYCLE);
    }
}

// Update Factory:
case MOTORCYCLE:
    return new Motorcycle(license);
```

### 3. **Polymorphism**
```java
// ParkingLot can work with any Vehicle type
public void parkVehicle(Vehicle vehicle) {
    VehicleType type = vehicle.getType();  // Polymorphic call
    ParkingSpot spot = findSpot(type);
    // ... park vehicle
}
```

### 4. **Type Safety**
- Abstract class ensures all vehicles have required methods
- Compiler enforces implementation

---

## Comparison: With vs Without Factory

### ❌ Without Factory Pattern:

```java
// Client code (Entry Gate)
public void processEntry(String type, String license) {
    Vehicle vehicle;
    
    // Client must know all vehicle classes
    if (type.equals("CAR")) {
        vehicle = new Car(license);
    } else if (type.equals("BIKE")) {
        vehicle = new Bike(license);
    } else if (type.equals("TRUCK")) {
        vehicle = new Truck(license);
    } else {
        throw new IllegalArgumentException("Unknown type");
    }
    
    parkingLot.parkVehicle(vehicle);
}

// Problems:
// ❌ Client tightly coupled to Car, Bike, Truck
// ❌ Adding new vehicle type requires changing client code
// ❌ Creation logic scattered across codebase
```

### ✅ With Factory Pattern:

```java
// Client code (Entry Gate)
public void processEntry(String type, String license) {
    // Simple: Just ask factory
    Vehicle vehicle = VehicleFactory.createVehicle(type, license);
    parkingLot.parkVehicle(vehicle);
}

// Benefits:
// ✅ Client doesn't know about Car, Bike, Truck
// ✅ Adding new vehicle type: only update Factory
// ✅ Creation logic centralized
// ✅ Easy to test (can mock Factory)
```

---

## Real-World Analogy

**Factory Pattern = Car Manufacturing Plant**

- **Customer** (Client): "I want a red car"
- **Factory** (VehicleFactory): Creates the car based on request
- **Customer** doesn't need to know:
  - Which assembly line to use
  - How to assemble parts
  - Internal manufacturing process

**In Parking Lot:**
- **Entry Gate** (Client): "I have a CAR with license ABC123"
- **VehicleFactory**: Creates Car instance
- **Entry Gate** doesn't need to know about Car class internals

---

## Interview Talking Points

When asked about this design:

1. **"Why Abstract Vehicle?"**
   - Cannot instantiate generic vehicle
   - Provides common structure
   - Forces subclasses to implement required methods

2. **"Why Inheritance?"**
   - Polymorphism: treat all vehicles the same
   - Code reuse: common properties/methods
   - Extensibility: easy to add new types

3. **"Why Factory Pattern?"**
   - Encapsulates creation logic
   - Client doesn't know concrete classes
   - Single place to modify creation
   - Follows Open/Closed Principle

4. **"How to add new vehicle type?"**
   - Create new class extending Vehicle
   - Add case to Factory
   - No changes to ParkingLot or client code

---

## Key Takeaways

1. **Abstract Vehicle** = Base class that cannot be instantiated
2. **Inheritance** = Car, Bike, Truck extend Vehicle (polymorphism)
3. **Factory Pattern** = Creates vehicles without exposing creation logic
4. **Benefits** = Separation of concerns, extensibility, type safety

This design follows **SOLID principles** and makes the system easy to extend!

