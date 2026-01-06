import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Immutable representation of a parking transaction. Stores the metadata
 * required for locating the vehicle and computing charges during exit.
 */
public class ParkingTicket {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Unique identifier printed on the ticket handed to the driver. */
    private final String ticketId;
    /** Time when the parking request was accepted. */
    private final LocalDateTime issuedAt;
    /** Slot allocated to the vehicle. */
    private final ParkingSlot allocatedSlot;
    /** Vehicle parked using this ticket. */
    private final Vehicle vehicle;

    public ParkingTicket(String ticketId, LocalDateTime issuedAt, ParkingSlot allocatedSlot, Vehicle vehicle) {
        this.ticketId = ticketId;
        this.issuedAt = issuedAt;
        this.allocatedSlot = allocatedSlot;
        this.vehicle = vehicle;
    }

    public String getTicketId() {
        return ticketId;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public ParkingSlot getAllocatedSlot() {
        return allocatedSlot;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    @Override
    public String toString() {
        return "Ticket{" + ticketId + ", issuedAt=" + issuedAt.format(FORMATTER) +
            ", vehicle=" + vehicle + ", slot=" + allocatedSlot + "}";
    }
}

