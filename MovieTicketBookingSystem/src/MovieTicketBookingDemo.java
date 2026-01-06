// Import LocalDateTime to schedule shows relative to current time.
import java.time.LocalDateTime;
// Import ArrayList to build a seat layout.
import java.util.ArrayList;
// Import List for convenient immutable seat selection lists.
import java.util.List;

// MovieTicketBookingDemo demonstrates the end-to-end booking workflow.
public class MovieTicketBookingDemo {
    // main acts as the entry point for the demo application.
    public static void main(String[] args) {
        // Create a sample movie instance with metadata.
        Movie movie = new Movie("MOV-101", "Inception", 148, "Sci-Fi");

        // Instantiate a theater representing the venue.
        Theater theater = new Theater("THE-001", "Prime Cinemas", "Seattle");
        // Create a screen within the theater with a capacity of 100 seats.
        Screen screen = new Screen("SCR-01", "IMAX", 100);
        // Register the screen with the theater.
        theater.addScreen(screen);

        // Prepare a seat layout that the show will use for bookings.
        List<Seat> seatLayout = new ArrayList<>();
        // Loop over rows to generate seat objects.
        for (int row = 1; row <= 5; row++) {
            // Loop over seat numbers within each row.
            for (int number = 1; number <= 10; number++) {
                // Choose seat category based on row position (front rows standard, back premium).
                SeatCategory category = row <= 3 ? SeatCategory.STANDARD : SeatCategory.PREMIUM;
                // Construct a seat identifier string like R1S1.
                String seatId = "R" + row + "S" + number;
                // Add the configured seat to the layout list.
                seatLayout.add(new Seat(seatId, "R" + row, number, category));
            }
        }

        // Create a show scheduled for the next day on the configured screen.
        Show show = new Show(movie, theater, screen, LocalDateTime.now().plusDays(1), seatLayout, 12.0);

        // Construct the payment processor context that drives the strategy.
        PaymentProcessor processor = new PaymentProcessor();
        // Instantiate the seat lock manager to coordinate concurrency.
        SeatLockManager seatLockManager = new SeatLockManager();
        // Build the booking service with payment and lock dependencies.
        BookingService bookingService = new BookingService(processor, seatLockManager);

        // Create a booking for a customer reserving two seats.
        Booking booking = bookingService.createBooking("user-101", show, List.of("R1S1", "R1S2"));

        // Choose a credit card payment strategy for the booking.
        PaymentStrategy paymentStrategy = new CreditCardPaymentStrategy("1234-XXXX-XXXX-5678", "123", "John Doe");
        // Confirm the booking by processing payment and marking seats booked.
        bookingService.confirmBooking(booking, paymentStrategy);

        // Print booking confirmation details to the console.
        System.out.println("Booking confirmed: " + booking.getBookingId() + " amount $" + booking.getAmountPaid());

        // Display the remaining count of available seats.
        System.out.println("Remaining available seats: " + show.availableSeats().size());

        // Demonstrate booking creation and cancellation to release seats.
        Booking booking2 = bookingService.createBooking("user-102", show, List.of("R4S5"));
        // Cancel the second booking to revert seat status.
        bookingService.cancelBooking(booking2);
        // Verify seat status after cancellation to ensure release.
        System.out.println("After cancellation seat status: " + show.getSeats().get("R4S5").getStatus());
    }
}

