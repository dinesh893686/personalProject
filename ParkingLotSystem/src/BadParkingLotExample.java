import java.util.List;

/**
 * BAD EXAMPLE: Using if-else/switch violates Open/Closed Principle
 * 
 * Problem: Every time you want to add a NEW allocation strategy,
 * you must MODIFY this class (add new if-else branch).
 * 
 * This violates OCP because:
 * 1. The class is NOT closed for modification
 * 2. You risk breaking existing code when adding new features
 * 3. Testing becomes harder (need to test entire method for each change)
 */
public class BadParkingLotExample {
    
    private String allocationStrategy = "NEAREST"; // Could be "NEAREST", "CHEAPEST", etc.
    private Gate entryGate; // Entry gate for distance calculation
    
    /**
     * BAD: This method violates OCP
     * Every new strategy requires modifying this method
     */
    public ParkingSpot findSpot(Vehicle vehicle, List<Level> levels) {
        // ❌ PROBLEM 1: Must modify this method to add new strategy
        if (allocationStrategy.equals("NEAREST")) {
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
            
        } else if (allocationStrategy.equals("CHEAPEST")) {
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
            
        } else if (allocationStrategy.equals("HANDICAP_FIRST")) {
            // 30 lines of logic for handicap priority
            // First try handicap spots, then regular spots
            // ... more code ...
            return null;
            
        } else {
            throw new IllegalArgumentException("Unknown strategy: " + allocationStrategy);
        }
        
        // ❌ PROBLEM 2: What if you want to add "EV_CHARGING" strategy?
        // You MUST come back here and add another else-if branch
        // This means MODIFYING existing, tested code
    }
    
    // Helper methods...
    private int calculateDistance(ParkingSpot spot, Gate gate) {
        return 0; // simplified
    }
}

/**
 * REAL-WORLD SCENARIO - Why this becomes a nightmare:
 * 
 * Month 1: You have NEAREST strategy (works fine)
 * Month 2: Customer wants CHEAPEST → Add else-if branch
 * Month 3: Customer wants HANDICAP_FIRST → Add else-if branch  
 * Month 4: Customer wants EV_CHARGING → Add else-if branch
 * Month 5: Customer wants PREMIUM_USER_NEAREST → Add else-if branch
 * Month 6: Customer wants TIME_BASED (cheap at night) → Add else-if branch
 * 
 * By Month 6, your findSpot() method has:
 * - 6 different if-else branches
 * - 180+ lines of code
 * - High risk of breaking existing strategies when adding new ones
 * - Hard to test (must test entire method for each strategy)
 * - Hard to maintain (one bug can affect all strategies)
 */

