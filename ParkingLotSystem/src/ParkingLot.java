import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Coordinates slot allocation, ticketing, and revenue tracking for the parking lot.
 * Provides synchronized operations so callers see a consistent snapshot even under concurrency.
 */
public class ParkingLot {

    /** Immutable copy of floors composing the parking facility. */
    private final List<ParkingFloor> floors;
    /** Lookup of currently available slots keyed by vehicle type. */
    private final Map<VehicleType, PriorityQueue<ParkingSlot>> availableSlotsByType;
    /** Active tickets keyed by ticket identifier for constant-time retrieval. */
    private final Map<String, ParkingTicket> activeTickets;
    /** Total slot counts per vehicle type to support reporting. */
    private final Map<VehicleType, Integer> totalSlotsByType;
    /** Sequence counter used to generate unique ticket ids. */
    private final AtomicInteger ticketSequence;
    /** Money collected so far by the parking lot. */
    private int totalRevenueCollected;

    /**
     * Creates a new parking lot from the provided floors and registers every slot.
     *
     * @param floors ordered list of floors (lower index = nearer).
     */
    public ParkingLot(List<ParkingFloor> floors) {
        if (floors == null || floors.isEmpty()) {
            throw new IllegalArgumentException("At least one floor must be configured");
        }
        this.floors = new ArrayList<>(floors);
        this.availableSlotsByType = new EnumMap<>(VehicleType.class);
        this.activeTickets = new HashMap<>();
        this.totalSlotsByType = new EnumMap<>(VehicleType.class);
        this.ticketSequence = new AtomicInteger(0);
        this.totalRevenueCollected = 0;

        // Prepare bookkeeping collections for each vehicle type beforehand.
        for (VehicleType type : VehicleType.values()) {
            availableSlotsByType.put(type, new PriorityQueue<>());
            totalSlotsByType.put(type, 0);
        }

        // Walk every slot once to populate availability queues and totals.
        for (ParkingFloor floor : floors) {
            for (ParkingSlot slot : floor.getSlots()) {
                VehicleType type = slot.getSupportedVehicleType();
                totalSlotsByType.put(type, totalSlotsByType.get(type) + 1);
                if (!slot.isOccupied()) {
                    availableSlotsByType.get(type).offer(slot);
                }
            }
        }
    }

    /**
     * Parks a vehicle into the nearest compatible slot, issuing a new ticket when successful.
     *
     * @param vehicle vehicle requesting parking.
     * @return parking ticket describing the allocation.
     * @throws IllegalStateException when no slots are available for the vehicle type.
     */
    public synchronized ParkingTicket parkVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle must be provided");
        }

        PriorityQueue<ParkingSlot> queue = availableSlotsByType.get(vehicle.getVehicleType());
        if (queue == null || queue.isEmpty()) {
            throw new IllegalStateException("No available slots for " + vehicle.getVehicleType());
        }

        // Polling from the priority queue yields the lowest floor/slot combination.
        ParkingSlot slot = queue.poll();
        slot.assignVehicle(vehicle);

        String ticketId = "TICKET-" + ticketSequence.incrementAndGet();
        ParkingTicket ticket = new ParkingTicket(ticketId, LocalDateTime.now(), slot, vehicle);
        activeTickets.put(ticketId, ticket);

        System.out.println("Vehicle " + vehicle.getRegistrationNumber() + " parked at " + slot
            + " [Ticket ID: " + ticketId + "]");
        return ticket;
    }

    /**
     * Unparks a vehicle using its ticket and accumulates revenue based on vehicle type.
     *
     * @param ticketId ticket identifier presented during exit.
     * @return the vehicle that was unparked.
     */
    public synchronized Vehicle unparkVehicle(String ticketId) {
        ParkingTicket ticket = activeTickets.remove(ticketId);
        if (ticket == null) {
            throw new IllegalArgumentException("Invalid ticket id: " + ticketId);
        }

        ParkingSlot slot = ticket.getAllocatedSlot();
        Vehicle vehicle = ticket.getVehicle();

        slot.vacate();
        availableSlotsByType.get(slot.getSupportedVehicleType()).offer(slot);

        int fee = vehicle.getVehicleType().getParkingFee();
        totalRevenueCollected += fee;

        System.out.println("Vehicle " + vehicle.getRegistrationNumber() + " unparked from " + slot
            + ". Fee collected: INR " + fee);
        return vehicle;
    }

    /**
     * Provides the number of free slots left for a particular vehicle type.
     */
    public synchronized int getAvailableSlots(VehicleType vehicleType) {
        PriorityQueue<ParkingSlot> queue = availableSlotsByType.get(vehicleType);
        return queue == null ? 0 : queue.size();
    }

    /** @return running total of revenue collected so far. */
    public synchronized int getTotalRevenue() {
        return totalRevenueCollected;
    }

    /**
     * Prints a human-readable snapshot of the entire parking lot status.
     * Helpful for debugging and demonstration purposes.
     */
    public synchronized void printStatus() {
        System.out.println("\n=== PARKING LOT STATUS ===");
        for (ParkingFloor floor : floors) {
            System.out.println("Floor " + floor.getFloorNumber() + ":");
            for (ParkingSlot slot : floor.getSlots()) {
                String occupancy = slot.isOccupied()
                    ? "Occupied by " + slot.getParkedVehicle().getRegistrationNumber()
                    : "Available";
                System.out.println("  - Slot " + slot.getSlotNumber() + " (" + slot.getSupportedVehicleType()
                    + ") : " + occupancy);
            }
        }
        for (VehicleType type : VehicleType.values()) {
            int total = totalSlotsByType.get(type);
            int available = getAvailableSlots(type);
            System.out.println("Total " + type + " slots: " + total + ", available: " + available);
        }
        System.out.println("Total revenue collected: INR " + totalRevenueCollected);
        System.out.println("===========================\n");
    }
}

