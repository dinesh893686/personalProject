// Import Objects for null-safety validations.
import java.util.Objects;

// Seat models an individual seat inside a screen for a particular show layout.
public class Seat {
    // seatId uniquely identifies the seat (combination of row and number).
    private final String seatId;
    // row stores the alphabetical row label.
    private final String row;
    // number represents the numeric position within the row.
    private final int number;
    // category indicates pricing tier associated with the seat.
    private final SeatCategory category;
    // status captures whether the seat is available, blocked, or booked.
    private SeatStatus status = SeatStatus.AVAILABLE;

    // Constructor initializes immutable seat attributes.
    public Seat(String seatId, String row, int number, SeatCategory category) {
        // Ensure we do not create a seat with a blank identifier.
        if (seatId == null || seatId.isBlank()) {
            throw new IllegalArgumentException("Seat id must be provided");
        }
        // Assign the validated identifier.
        this.seatId = seatId;
        // Persist the non-null row label.
        this.row = Objects.requireNonNull(row, "Row must be provided");
        // Store the numeric position in the row.
        this.number = number;
        // Capture the non-null category tier.
        this.category = Objects.requireNonNull(category, "Seat category must be provided");
    }

    // getSeatId returns the immutable seat identifier.
    public String getSeatId() {
        return seatId;
    }

    // getRow exposes the row label.
    public String getRow() {
        return row;
    }

    // getNumber returns the specific seat number within the row.
    public int getNumber() {
        return number;
    }

    // getCategory reveals the pricing tier for the seat.
    public SeatCategory getCategory() {
        return category;
    }

    // getStatus allows callers to examine the current availability status.
    public SeatStatus getStatus() {
        return status;
    }

    // setStatus updates the seat state during booking workflows.
    public void setStatus(SeatStatus status) {
        this.status = status;
    }
}

