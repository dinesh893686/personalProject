import java.util.List;

/**
 * GOOD EXAMPLE: Using Strategy Pattern follows Open/Closed Principle
 * 
 * Solution: The ParkingLot class is CLOSED for modification
 * but OPEN for extension (new strategies can be added)
 */

// Strategy Interface - defines the contract
interface SpotAllocationStrategy {
    ParkingSpot findSpot(VehicleType vehicle, List<Level> levels);
}

// Concrete Strategy 1
class NearestSpotStrategy implements SpotAllocationStrategy {
    private Gate entryGate;
    
    public NearestSpotStrategy(Gate entryGate) {
        this.entryGate = entryGate;
    }
    
    @Override
    public ParkingSpot findSpot(VehicleType vehicle, List<Level> levels) {
        // 30 lines of logic to find nearest spot
        ParkingSpot nearest = null;
        int minDistance = Integer.MAX_VALUE;
        for (Level level : levels) {
            for (ParkingSpot spot : level.getSpots()) {
                if (spot.isFree() && spot.canFit(vehicle)) {
                    int distance = calculateDistance(spot, entryGate);
                    if (distance < minDistance) {
                        minDistance = distance;
                        nearest = spot;
                    }
                }
            }
        }
        return nearest;
    }
    
    private int calculateDistance(ParkingSpot spot, Gate gate) {
        return 0; // simplified
    }
}

// Concrete Strategy 2
class CheapestSpotStrategy implements SpotAllocationStrategy {
    @Override
    public ParkingSpot findSpot(VehicleType vehicle, List<Level> levels) {
        // 30 lines of logic to find cheapest spot
        ParkingSpot cheapest = null;
        int minCost = Integer.MAX_VALUE;
        for (Level level : levels) {
            for (ParkingSpot spot : level.getSpots()) {
                if (spot.isFree() && spot.canFit(vehicle)) {
                    int cost = spot.getCost();
                    if (cost < minCost) {
                        minCost = cost;
                        cheapest = spot;
                    }
                }
            }
        }
        return cheapest;
    }
}

// Concrete Strategy 3 - Added later WITHOUT modifying ParkingLot
class HandicapFirstStrategy implements SpotAllocationStrategy {
    @Override
    public ParkingSpot findSpot(VehicleType vehicle, List<Level> levels) {
        // First try handicap spots, then regular spots
        // ... implementation ...
        return null;
    }
}

// Concrete Strategy 4 - Added even later, still NO modification to ParkingLot
class EVChargingStrategy implements SpotAllocationStrategy {
    @Override
    public ParkingSpot findSpot(VehicleType vehicle, List<Level> levels) {
        // Prefer spots with EV charging capability
        // ... implementation ...
        return null;
    }
}

/**
 * ✅ GOOD: ParkingLot class - CLOSED for modification
 */
public class GoodParkingLotExample {
    
    // Strategy is injected (dependency injection)
    private SpotAllocationStrategy spotAllocationStrategy;
    
    public GoodParkingLotExample(SpotAllocationStrategy strategy) {
        this.spotAllocationStrategy = strategy;
    }
    
    /**
     * ✅ This method NEVER needs to change!
     * It's CLOSED for modification
     * But OPEN for extension (new strategies can be added)
     */
    public ParkingSpot findSpot(VehicleType vehicle, List<Level> levels) {
        // ✅ No if-else, no switch!
        // ✅ Just delegates to the strategy
        // ✅ Adding new strategy = new class, NO change here
        return spotAllocationStrategy.findSpot(vehicle, levels);
    }
    
    // Can change strategy at runtime
    public void setStrategy(SpotAllocationStrategy strategy) {
        this.spotAllocationStrategy = strategy;
    }
}

/**
 * REAL-WORLD SCENARIO - How Strategy Pattern helps:
 * 
 * Month 1: NearestSpotStrategy (works fine)
 * Month 2: Customer wants CHEAPEST → Create CheapestSpotStrategy class
 *          ✅ NO changes to ParkingLot or NearestSpotStrategy
 * Month 3: Customer wants HANDICAP_FIRST → Create HandicapFirstStrategy class
 *          ✅ NO changes to ParkingLot or existing strategies
 * Month 4: Customer wants EV_CHARGING → Create EVChargingStrategy class
 *          ✅ NO changes to ParkingLot or existing strategies
 * 
 * Benefits:
 * - ParkingLot remains unchanged (closed for modification)
 * - New strategies can be added (open for extension)
 * - Each strategy is isolated (easier to test)
 * - Lower risk of breaking existing code
 * - Follows Single Responsibility Principle
 */

// Dummy classes for compilation
class ParkingSpot {
    boolean isFree() { return false; }
    boolean canFit(VehicleType v) { return false; }
    int getCost() { return 0; }
}

class VehicleType {}
class Level {
    java.util.List<ParkingSpot> getSpots() { return null; }
}
class Gate {}

