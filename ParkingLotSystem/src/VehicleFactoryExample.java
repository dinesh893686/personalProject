/**
 * VEHICLE HIERARCHY & FACTORY PATTERN EXAMPLE
 * 
 * This demonstrates:
 * 1. Abstract VehicleExample class
 * 2. Inheritance (CarExample, BikeExample, TruckExample extend VehicleExample)
 * 3. Factory Pattern (VehicleFactoryExample creates vehicles)
 */

// ============================================
// PART 1: Abstract VehicleExample Class
// ============================================

/**
 * Abstract VehicleExample - cannot be instantiated directly
 * 
 * Why Abstract?
 * - You can't park a generic "VehicleExample"
 * - Must be a specific type (CarExample, BikeExample, TruckExample)
 * - Provides common structure for all vehicles
 */
abstract class VehicleExample {
    protected String license;      // License plate number
    protected VehicleTypeExample type;     // Type of vehicle
    
    /**
     * Constructor - called by subclasses
     */
    public VehicleExample(String license, VehicleTypeExample type) {
        if (license == null || license.isBlank()) {
            throw new IllegalArgumentException("License cannot be empty");
        }
        this.license = license;
        this.type = type;
    }
    
    /**
     * Abstract method - must be implemented by subclasses
     */
    public abstract VehicleTypeExample getType();
    
    /**
     * Common method - shared by all vehicles
     */
    public String getLicense() {
        return license;
    }
    
    @Override
    public String toString() {
        return type + " with license " + license;
    }
}

// Vehicle Type Enum
enum VehicleTypeExample {
    CAR, BIKE, TRUCK
}

// ============================================
// PART 2: Inheritance Hierarchy
// ============================================

/**
 * CarExample - extends VehicleExample
 * Represents a car vehicle
 */
class CarExample extends VehicleExample {
    public CarExample(String license) {
        super(license, VehicleTypeExample.CAR);  // Call parent constructor
    }
    
    @Override
    public VehicleTypeExample getType() {
        return VehicleTypeExample.CAR;
    }
    
    // Car-specific method
    public int getNumberOfDoors() {
        return 4;
    }
}

/**
 * BikeExample - extends VehicleExample
 * Represents a bike/motorcycle vehicle
 */
class BikeExample extends VehicleExample {
    public BikeExample(String license) {
        super(license, VehicleTypeExample.BIKE);
    }
    
    @Override
    public VehicleTypeExample getType() {
        return VehicleTypeExample.BIKE;
    }
    
    // Bike-specific method
    public boolean hasSidecar() {
        return false;
    }
}

/**
 * TruckExample - extends VehicleExample
 * Represents a truck vehicle
 */
class TruckExample extends VehicleExample {
    public TruckExample(String license) {
        super(license, VehicleTypeExample.TRUCK);
    }
    
    @Override
    public VehicleTypeExample getType() {
        return VehicleTypeExample.TRUCK;
    }
    
    // Truck-specific method
    public double getWeight() {
        return 5000.0;  // kg
    }
}

// ============================================
// PART 3: Factory Pattern
// ============================================

/**
 * VehicleFactoryExample - Creates VehicleExample instances
 * 
 * Factory Pattern Benefits:
 * 1. Encapsulates object creation logic
 * 2. Client doesn't need to know CarExample, BikeExample, TruckExample classes
 * 3. Single place to modify creation logic
 * 4. Easy to add new vehicle types
 */
class VehicleFactoryExample {
    
    /**
     * Factory method - creates VehicleExample based on type
     * 
     * @param type Vehicle type (CAR, BIKE, TRUCK)
     * @param license License plate number
     * @return VehicleExample instance (polymorphic)
     */
    public static VehicleExample createVehicle(VehicleTypeExample type, String license) {
        switch (type) {
            case CAR:
                return new CarExample(license);
            case BIKE:
                return new BikeExample(license);
            case TRUCK:
                return new TruckExample(license);
            default:
                throw new IllegalArgumentException("Unknown vehicle type: " + type);
        }
    }
    
    /**
     * Alternative: Create from string (e.g., from user input)
     */
    public static VehicleExample createVehicle(String typeString, String license) {
        try {
            VehicleTypeExample type = VehicleTypeExample.valueOf(typeString.toUpperCase());
            return createVehicle(type, license);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid vehicle type: " + typeString);
        }
    }
}

// ============================================
// DEMONSTRATION
// ============================================

public class VehicleFactoryExample {
    
    public static void main(String[] args) {
        System.out.println("=== VEHICLE HIERARCHY & FACTORY PATTERN ===\n");
        
        // ============================================
        // Demonstration 1: Direct Instantiation (without Factory)
        // ============================================
        System.out.println("1. Direct Instantiation:");
        CarExample car1 = new CarExample("ABC123");
        BikeExample bike1 = new BikeExample("XYZ789");
        TruckExample truck1 = new TruckExample("DEF456");
        
        System.out.println("   " + car1);
        System.out.println("   " + bike1);
        System.out.println("   " + truck1);
        
        // ============================================
        // Demonstration 2: Polymorphism
        // ============================================
        System.out.println("\n2. Polymorphism (treating all as VehicleExample):");
        VehicleExample vehicle1 = new CarExample("CAR001");
        VehicleExample vehicle2 = new BikeExample("BIKE001");
        VehicleExample vehicle3 = new TruckExample("TRUCK001");
        
        // All can be used the same way
        System.out.println("   " + vehicle1.getType() + " - " + vehicle1.getLicense());
        System.out.println("   " + vehicle2.getType() + " - " + vehicle2.getLicense());
        System.out.println("   " + vehicle3.getType() + " - " + vehicle3.getLicense());
        
        // ============================================
        // Demonstration 3: Factory Pattern
        // ============================================
        System.out.println("\n3. Factory Pattern (encapsulated creation):");
        
        // Client doesn't know about CarExample, BikeExample, TruckExample classes
        VehicleExample car2 = VehicleFactoryExample.createVehicle(VehicleTypeExample.CAR, "CAR002");
        VehicleExample bike2 = VehicleFactoryExample.createVehicle(VehicleTypeExample.BIKE, "BIKE002");
        VehicleExample truck2 = VehicleFactoryExample.createVehicle(VehicleTypeExample.TRUCK, "TRUCK002");
        
        System.out.println("   Created via Factory: " + car2);
        System.out.println("   Created via Factory: " + bike2);
        System.out.println("   Created via Factory: " + truck2);
        
        // ============================================
        // Demonstration 4: Factory from String (real-world scenario)
        // ============================================
        System.out.println("\n4. Factory from String (Entry Gate scenario):");
        
        // Entry Gate receives vehicle type as string (from user input or sensor)
        String[] vehicleInputs = {
            "CAR,LICENSE001",
            "BIKE,LICENSE002",
            "TRUCK,LICENSE003"
        };
        
        for (String input : vehicleInputs) {
            String[] parts = input.split(",");
            String type = parts[0];
            String license = parts[1];
            
            VehicleExample vehicle = VehicleFactoryExample.createVehicle(type, license);
            System.out.println("   Entry Gate: " + vehicle);
            
            // Park vehicle (doesn't care about concrete type)
            // parkingLot.parkVehicle(vehicle);
        }
        
        // ============================================
        // Demonstration 5: Why Abstract?
        // ============================================
        System.out.println("\n5. Why VehicleExample is Abstract:");
        System.out.println("   ❌ Cannot do: new VehicleExample() - compilation error");
        System.out.println("   ✅ Must use: new CarExample(), new BikeExample(), new TruckExample()");
        System.out.println("   ✅ Or use: VehicleFactoryExample.createVehicle()");
        
        // This would cause compilation error:
        // VehicleExample generic = new VehicleExample("TEST", VehicleTypeExample.CAR);  // ❌ Error!
        
        // ============================================
        // Key Points Summary
        // ============================================
        System.out.println("\n=== KEY POINTS ===");
        System.out.println("1. Vehicle is ABSTRACT → cannot instantiate directly");
        System.out.println("2. Car, Bike, Truck EXTEND Vehicle → inheritance hierarchy");
        System.out.println("3. Factory Pattern → encapsulates creation logic");
        System.out.println("4. Polymorphism → all vehicles treated the same");
        System.out.println("5. Extensibility → easy to add new vehicle types");
    }
}

/**
 * SUMMARY:
 * 
 * Abstract VehicleExample:
 * - Base class that cannot be instantiated
 * - Provides common structure (license, type)
 * - Forces subclasses to implement getType()
 * 
 * Inheritance:
 * - CarExample, BikeExample, TruckExample extend VehicleExample
 * - Polymorphism: all can be treated as VehicleExample
 * - Code reuse: common properties/methods
 * 
 * Factory Pattern:
 * - VehicleFactoryExample.createVehicle() creates instances
 * - Client doesn't know about CarExample, BikeExample, TruckExample
 * - Single place to modify creation logic
 * - Easy to extend with new vehicle types
 */

