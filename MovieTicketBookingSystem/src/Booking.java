// Import LocalDateTime to time-stamp booking creation.
import java.time.LocalDateTime;
// Import List to hold reserved seats.
import java.util.List;
// Import UUID to generate booking identifiers.
import java.util.UUID;

// Booking encapsulates the reservation of seats for a user and show.
public class Booking {
    // bookingId uniquely identifies this booking transaction.
    private final String bookingId;
    // userId indicates which customer initiated the booking.
    private final String userId;
    // show references the scheduled show associated with the booking.
    private final Show show;
    // seatsReserved captures the list of seat objects blocked for the user.
    private final List<Seat> seatsReserved;
    // createdAt records when the booking was initiated.
    private final LocalDateTime createdAt;
    // status tracks the lifecycle stage of the booking.
    private BookingStatus status;
    // amountPaid stores the settled payment amount once confirmed.
    private double amountPaid;

    // Constructor instantiates a booking with the necessary context.
    public Booking(String userId, Show show, List<Seat> seatsReserved) {
        // Generate a unique identifier for later lookup.
        this.bookingId = UUID.randomUUID().toString();
        // Record the user initiating the booking.
        this.userId = userId;
        // Store the show for which seats are being reserved.
        this.show = show;
        // Capture the specific seats currently blocked.
        this.seatsReserved = seatsReserved;
        // Timestamp the booking creation moment.
        this.createdAt = LocalDateTime.now();
        // Initialize the booking in the PENDING state until payment succeeds.
        this.status = BookingStatus.PENDING;
    }

    // getBookingId exposes the immutable booking identifier.
    public String getBookingId() {
        return bookingId;
    }

    // getUserId returns the user associated with this booking.
    public String getUserId() {
        return userId;
    }

    // getShow reveals the show context for the booking.
    public Show getShow() {
        return show;
    }

    // getSeatsReserved provides access to the seats blocked for the user.
    public List<Seat> getSeatsReserved() {
        return seatsReserved;
    }

    // getCreatedAt returns the creation timestamp.
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // getStatus reports the current booking status.
    public BookingStatus getStatus() {
        return status;
    }

    // getAmountPaid returns the total amount collected from the customer.
    public double getAmountPaid() {
        return amountPaid;
    }

    // confirm transitions the booking to CONFIRMED and records payment amount.
    public void confirm(double amount) {
        this.status = BookingStatus.CONFIRMED;
        this.amountPaid = amount;
    }

    // cancel moves the booking to CANCELLED (and seat release happens externally).
    public void cancel() {
        this.status = BookingStatus.CANCELLED;
    }
}

