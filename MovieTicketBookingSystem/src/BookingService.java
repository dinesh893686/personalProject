import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class BookingService {
    // paymentProcessor coordinates payment strategy execution (Strategy pattern context).
    private final PaymentProcessor paymentProcessor;
    // seatLockManager centralizes fine-grained seat locking to guard against concurrent conflicts.
    private final SeatLockManager seatLockManager;

    public BookingService(PaymentProcessor paymentProcessor, SeatLockManager seatLockManager) {
        // store the payment processor dependency.
        this.paymentProcessor = Objects.requireNonNull(paymentProcessor, "Payment processor required");
        // store the seat lock manager dependency.
        this.seatLockManager = Objects.requireNonNull(seatLockManager, "SeatLockManager required");
    }

    public Booking createBooking(String userId, Show show, List<String> seatIds) {
        // idsCopy ensures downstream operations do not mutate caller supplied list.
        List<String> idsCopy = new ArrayList<>(seatIds);
        // Acquire locks for the requested seats before reading or mutating seat state.
        seatLockManager.lockSeats(idsCopy);
        try {
            // seats collects the seat entities while the locks are held.
            List<Seat> seats = idsCopy.stream()
                .map(id -> {
                    Seat seat = show.getSeats().get(id);
                    if (seat == null) {
                        throw new IllegalArgumentException("Seat " + id + " not part of show");
                    }
                    if (seat.getStatus() != SeatStatus.AVAILABLE) {
                        throw new IllegalStateException("Seat " + id + " not available");
                    }
                    seat.setStatus(SeatStatus.BLOCKED);
                    return seat;
                })
                .collect(Collectors.toList());
            return new Booking(userId, show, seats);
        } finally {
            // Always release the seat locks even if validation fails.
            seatLockManager.unlockSeats(idsCopy);
        }
    }

    public void confirmBooking(Booking booking, PaymentStrategy paymentStrategy) {
        // Extract seat ids from the booking in a stable order before locking.
        List<String> seatIds = booking.getSeatsReserved().stream()
            .map(Seat::getSeatId)
            .collect(Collectors.toCollection(ArrayList::new));
        // lock the seats to prevent concurrent modifications during payment and state transition.
        seatLockManager.lockSeats(seatIds);
        try {
            // Validate that every seat remains blocked before payment.
            for (Seat seat : booking.getSeatsReserved()) {
                // Reject booking if any seat is no longer blocked (race condition).
                if (seat.getStatus() != SeatStatus.BLOCKED) {
                    throw new IllegalStateException("Seat " + seat.getSeatId() + " not blocked for booking");
                }
            }
            // Install the caller-provided payment strategy on the processor.
            paymentProcessor.setStrategy(paymentStrategy);
            // Compute the total payable amount based on seat categories.
            double amount = computeAmount(booking);
            // Execute the payment using the configured strategy.
            boolean success = paymentProcessor.pay(booking.getUserId(), amount);
            // Handle unsuccessful payments by rolling back seat state.
            if (!success) {
                // Flip booking status to cancelled.
                booking.cancel();
                // Release all seats back to available status.
                booking.getSeatsReserved().forEach(seat -> seat.setStatus(SeatStatus.AVAILABLE));
                throw new IllegalStateException("Payment failed");
            }
            // Mark booking as confirmed with the amount paid.
            booking.confirm(amount);
            // Update each seat to a booked state.
            booking.getSeatsReserved().forEach(seat -> seat.setStatus(SeatStatus.BOOKED));
        } finally {
            // Ensure locks are released to prevent deadlock.
            seatLockManager.unlockSeats(seatIds);
        }
    }

    public void cancelBooking(Booking booking) {
        // Collect seat ids before locking.
        List<String> seatIds = booking.getSeatsReserved().stream()
            .map(Seat::getSeatId)
            .collect(Collectors.toCollection(ArrayList::new));
        // Acquire the locks before mutating seat status.
        seatLockManager.lockSeats(seatIds);
        try {
            // Update booking status to cancelled to reflect state change.
            booking.cancel();
            // Iterate through seats resetting their status to available.
            booking.getSeatsReserved().forEach(seat -> seat.setStatus(SeatStatus.AVAILABLE));
        } finally {
            // Always release locks even when exceptions occur.
            seatLockManager.unlockSeats(seatIds);
        }
    }

    private double computeAmount(Booking booking) {
        // Sum over each seat to determine total payable amount.
        return booking.getSeatsReserved().stream()
            .mapToDouble(seat -> {
                // multiplier adjusts cost depending on seat category.
                double multiplier = switch (seat.getCategory()) {
                    case STANDARD -> 1.0;
                    case PREMIUM -> 1.4;
                    case RECLINER -> 1.8;
                };
                // Calculate price per seat by applying multiplier to base price.
                return booking.getShow().getBasePrice() * multiplier;
            })
            .sum();
    }
}

