import java.util.ArrayList;
import java.util.List;

/**
 * COMPOSITION PATTERN EXPLANATION
 * 
 * This file demonstrates why Composition is used for Level → ParkingSpot relationship
 */

// ============================================
// ✅ COMPOSITION (Correct for Level → ParkingSpot)
// ============================================

/**
 * LevelExample uses COMPOSITION with ParkingSpotExample
 * 
 * Why Composition?
 * 1. LevelExample CREATES its spots (strong ownership)
 * 2. Spots are destroyed when LevelExample is destroyed (lifecycle dependency)
 * 3. Spots cannot exist without LevelExample (no independent existence)
 * 4. Spots are physically part of the LevelExample (part-of relationship)
 */
class LevelExample {
    private final int floorNo;
    private final List<ParkingSpotExample> spots;  // ✅ COMPOSITION
    
    /**
     * LevelExample creates its own spots - this is Composition
     */
    public LevelExample(int floorNo, int numSpots) {
        this.floorNo = floorNo;
        this.spots = new ArrayList<>();
        
        // ✅ LevelExample CREATES its spots (strong ownership)
        for (int i = 1; i <= numSpots; i++) {
            String spotId = "L" + floorNo + "-S" + i;
            spots.add(new ParkingSpotExample(spotId, this));  // LevelExample creates spot
        }
        
        System.out.println("Level " + floorNo + " created with " + numSpots + " spots");
    }
    
    public List<ParkingSpotExample> getSpots() {
        return new ArrayList<>(spots);  // Defensive copy
    }
    
    public int getFloorNo() {
        return floorNo;
    }
}

/**
 * ParkingSpotExample - part of LevelExample (Composition)
 */
class ParkingSpotExample {
    private final String id;
    private final LevelExample level;  // Immutable reference to parent
    private boolean isFree;
    
    /**
     * Spot is created by LevelExample and knows its parent
     * This relationship is immutable (composition)
     */
    public ParkingSpotExample(String id, LevelExample level) {
        this.id = id;
        this.level = level;  // ✅ Composition: spot belongs to level
        this.isFree = true;
        System.out.println("  Created " + id + " on Level " + level.getFloorNo());
    }
    
    public String getId() {
        return id;
    }
    
    public LevelExample getLevel() {
        return level;  // Read-only - cannot change parent
    }
    
    public boolean isFree() {
        return isFree;
    }
    
    public void occupy() {
        this.isFree = false;
    }
    
    public void free() {
        this.isFree = true;
    }
    
    @Override
    public String toString() {
        return id + " (Level " + level.getFloorNo() + ")";
    }
}

// ============================================
// ❌ AGGREGATION (Wrong for Level → ParkingSpot)
// ============================================

/**
 * This shows what it would look like with Aggregation (WRONG for this use case)
 * 
 * Why Aggregation is wrong here:
 * - Spots can exist without Level
 * - Spots can be moved between levels
 * - No strong ownership
 */
class LevelWithAggregation {
    @SuppressWarnings("unused")
    private int floorNo;
    @SuppressWarnings("unused")
    private List<ParkingSpotExample> spots;  // ❌ AGGREGATION (wrong!)
    
    /**
     * Level receives spots from outside (weak ownership)
     */
    public void setSpots(List<ParkingSpotExample> spots) {
        this.spots = spots;  // Spots created elsewhere
    }
    
    // Problem: Spots can exist without Level
    // Problem: Spots can be moved to different Level
    // Problem: No lifecycle dependency
}

// ============================================
// DEMONSTRATION
// ============================================

public class CompositionExample {
    
    public static void main(String[] args) {
        System.out.println("=== COMPOSITION DEMONSTRATION ===\n");
        
        // Create Level 1 with 5 spots
        System.out.println("Creating Level 1:");
        LevelExample level1 = new LevelExample(1, 5);
        
        // Create Level 2 with 3 spots
        System.out.println("\nCreating Level 2:");
        @SuppressWarnings("unused")
        LevelExample level2 = new LevelExample(2, 3);
        
        // Access spots through Level
        System.out.println("\n=== Accessing Spots ===");
        List<ParkingSpotExample> spots1 = level1.getSpots();
        System.out.println("Level 1 has " + spots1.size() + " spots:");
        for (ParkingSpotExample spot : spots1) {
            System.out.println("  - " + spot);
        }
        
        // Key Point: Spots cannot exist without Level
        // If we try to create a spot without a level:
        // ParkingSpotExample orphanSpot = new ParkingSpotExample("ORPHAN", null);  // ❌ Doesn't make sense!
        
        System.out.println("\n=== Key Characteristics of Composition ===");
        System.out.println("1. LevelExample CREATES its spots (strong ownership)");
        System.out.println("2. Spots are destroyed when LevelExample is destroyed");
        System.out.println("3. Spots cannot exist without LevelExample");
        System.out.println("4. Spots are physically part of LevelExample");
        
        System.out.println("\n=== When Level is Destroyed ===");
        level1 = null;  // Level 1 is no longer referenced
        System.gc();    // Suggest garbage collection (for demonstration)
        
        // All spots from Level 1 are also eligible for garbage collection
        // This demonstrates lifecycle dependency (Composition)
    }
}

/**
 * SUMMARY:
 * 
 * Composition (LevelExample → ParkingSpotExample):
 * ✅ LevelExample creates spots
 * ✅ Spots destroyed with LevelExample
 * ✅ Strong ownership
 * ✅ "Part-of" relationship
 * ✅ Matches real-world (spots are on floors)
 * 
 * Why not Aggregation?
 * ❌ Spots can exist without Level (doesn't match reality)
 * ❌ Spots can move between levels (doesn't match reality)
 * ❌ Weak ownership (not appropriate here)
 */

