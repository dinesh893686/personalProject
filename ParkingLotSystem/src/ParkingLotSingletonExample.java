import java.util.List;

/**
 * SINGLETON PATTERN EXPLANATION for ParkingLot
 * 
 * getInstance() is the method that ensures only ONE instance of ParkingLot exists
 * throughout the entire application.
 * 
 * Why Singleton for ParkingLot?
 * - There should be only ONE parking lot in the system
 * - All entry/exit gates should access the same parking lot
 * - All vehicles should park in the same parking lot
 * - Prevents confusion from multiple parking lot instances
 */

/**
 * ❌ WITHOUT Singleton (BAD):
 * Multiple instances can be created, causing problems
 */
class BadParkingLot {
    private List<Level> levels;
    
    public BadParkingLot(List<Level> levels) {
        this.levels = levels;
    }
    
    // Problem: Anyone can create multiple instances
    // BadParkingLot lot1 = new BadParkingLot(levels);
    // BadParkingLot lot2 = new BadParkingLot(levels);  // ❌ Different instance!
    // Now you have 2 parking lots - which one is the real one?
}

/**
 * ✅ WITH Singleton (GOOD):
 * Only ONE instance can exist
 */
public class ParkingLotSingletonExample {
    
    // Step 1: Private static instance (the ONE and ONLY instance)
    private static ParkingLotSingletonExample instance;
    
    // Step 2: Private fields
    private List<Level> levels;
    private int totalRevenue;
    
    // Step 3: Private constructor (prevents "new ParkingLot()" from outside)
    private ParkingLotSingletonExample(List<Level> levels) {
        this.levels = levels;
        this.totalRevenue = 0;
        System.out.println("ParkingLot instance created (only once!)");
    }
    
    /**
     * ✅ getInstance() - THE KEY METHOD
     * 
     * What it does:
     * 1. Checks if instance already exists
     * 2. If NO → Creates it (first time only)
     * 3. If YES → Returns the existing one
     * 
     * Result: Always returns the SAME instance
     */
    public static ParkingLotSingletonExample getInstance(List<Level> levels) {
        // Lazy initialization: Create only when first needed
        if (instance == null) {
            // Thread-safe: Use synchronized for multi-threaded environments
            synchronized (ParkingLotSingletonExample.class) {
                // Double-check locking pattern
                if (instance == null) {
                    instance = new ParkingLotSingletonExample(levels);
                }
            }
        }
        return instance;
    }
    
    /**
     * Alternative: Eager initialization (simpler, but creates instance immediately)
     */
    // private static final ParkingLotSingletonExample instance = 
    //     new ParkingLotSingletonExample(levels);
    // 
    // public static ParkingLotSingletonExample getInstance() {
    //     return instance;  // Always returns the same instance
    // }
    
    // Business methods
    public void parkVehicle(Vehicle vehicle) {
        // Parking logic...
        System.out.println("Vehicle parked");
    }
    
    public int getTotalRevenue() {
        return totalRevenue;
    }
}

/**
 * USAGE EXAMPLE:
 * 
 * // First call - creates the instance
 * ParkingLot lot1 = ParkingLot.getInstance(levels);
 * 
 * // Second call - returns the SAME instance (not a new one!)
 * ParkingLot lot2 = ParkingLot.getInstance(levels);
 * 
 * // lot1 == lot2  → TRUE (same object in memory)
 * 
 * // Entry Gate 1
 * ParkingLot lot = ParkingLot.getInstance(levels);
 * lot.parkVehicle(car1);
 * 
 * // Entry Gate 2 (different part of code)
 * ParkingLot sameLot = ParkingLot.getInstance(levels);  // Same instance!
 * sameLot.parkVehicle(car2);
 * 
 * // Both cars park in the SAME parking lot ✅
 */

// Dummy classes for compilation
class Level {}
class Vehicle {}

