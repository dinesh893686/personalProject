/**
 * Models an individual parking slot within a floor.
 * Each slot is typed to signal which vehicles are allowed and keeps track
 * of occupancy state for allocation algorithms.
 */
public class ParkingSlot implements Comparable<ParkingSlot> {

    /** Floor identifier (1-indexed) simplifying nearest-slot comparisons. */
    private final int floorNumber;
    /** Slot identifier within the floor (1-indexed) used for proximity sorting. */
    private final int slotNumber;
    /** Vehicle category this slot is designed to host. */
    private final VehicleType supportedVehicleType;

    /** Whether a vehicle currently occupies the slot. */
    private boolean occupied;
    /** Reference to the vehicle for reporting visibility. */
    private Vehicle parkedVehicle;

    public ParkingSlot(int floorNumber, int slotNumber, VehicleType supportedVehicleType) {
        this.floorNumber = floorNumber;
        this.slotNumber = slotNumber;
        this.supportedVehicleType = supportedVehicleType;
    }

    /**
     * Marks the slot as occupied by the provided vehicle.
     * Caller must ensure compatibility before invoking.
     */
    public void assignVehicle(Vehicle vehicle) {
        if (occupied) {
            throw new IllegalStateException("Slot already occupied: " + this);
        }
        this.occupied = true;
        this.parkedVehicle = vehicle;
    }

    /**
     * Clears the slot state so that it becomes available for reuse.
     */
    public void vacate() {
        if (!occupied) {
            throw new IllegalStateException("Slot already vacant: " + this);
        }
        this.occupied = false;
        this.parkedVehicle = null;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public int getSlotNumber() {
        return slotNumber;
    }

    public VehicleType getSupportedVehicleType() {
        return supportedVehicleType;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public Vehicle getParkedVehicle() {
        return parkedVehicle;
    }

    @Override
    public int compareTo(ParkingSlot other) {
        // Compare floor first so lower floors win. If tied, compare slot numbers.
        if (this.floorNumber != other.floorNumber) {
            return Integer.compare(this.floorNumber, other.floorNumber);
        }
        return Integer.compare(this.slotNumber, other.slotNumber);
    }

    @Override
    public String toString() {
        return "Floor " + floorNumber + " Slot " + slotNumber + " (" + supportedVehicleType + ")";
    }
}

