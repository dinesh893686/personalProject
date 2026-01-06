import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a single floor within the parking lot.
 * Holds a collection of slots while keeping them immutable from outside callers
 * to preserve integrity of the slot registry.
 */
public class ParkingFloor {

    /** Identifier used for customer-facing messages (1-indexed). */
    private final int floorNumber;
    /** Internal list of slots residing on this floor. */
    private final List<ParkingSlot> slots;

    public ParkingFloor(int floorNumber, List<ParkingSlot> slots) {
        this.floorNumber = floorNumber;
        this.slots = new ArrayList<>(slots);
    }

    /** @return floor number displayed on tickets. */
    public int getFloorNumber() {
        return floorNumber;
    }

    /**
     * Exposes an unmodifiable view so callers can inspect without mutating.
     */
    public List<ParkingSlot> getSlots() {
        return Collections.unmodifiableList(slots);
    }

    @Override
    public String toString() {
        return "Floor " + floorNumber + " with " + slots.size() + " slots";
    }
}

