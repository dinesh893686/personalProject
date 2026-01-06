// Import date-time classes to timestamp show start times.
import java.time.LocalDateTime;
// Import map implementation preserving insertion order for seat layout.
import java.util.LinkedHashMap;
// Import collection types to capture seat layout input.
import java.util.List;
import java.util.Map;
// Import Objects to enforce non-null validations.
import java.util.Objects;
// Import UUID to generate globally unique show identifiers.
import java.util.UUID;
// Import stream utilities for deriving filtered seat lists.
import java.util.stream.Collectors;

// Show represents a scheduled screening of a movie in a specific theater and screen.
public class Show {
    // showId uniquely identifies this particular screening.
    private final String showId;
    // movie references the film being shown.
    private final Movie movie;
    // theater points to the venue hosting the show.
    private final Theater theater;
    // screen points to the auditorium where the show happens.
    private final Screen screen;
    // startTime specifies when the show begins.
    private final LocalDateTime startTime;
    // seats maps seat identifiers to concrete Seat objects for booking.
    private final Map<String, Seat> seats;
    // basePrice captures the standard ticket price before category multipliers.
    private final double basePrice;

    // Constructor wires together show metadata with a prepared seat layout.
    public Show(Movie movie, Theater theater, Screen screen, LocalDateTime startTime, List<Seat> seatLayout, double basePrice) {
        // Generate a new UUID to uniquely track this show.
        this.showId = UUID.randomUUID().toString();
        // Store the non-null movie reference.
        this.movie = Objects.requireNonNull(movie, "Movie must be provided");
        // Store the non-null theater reference.
        this.theater = Objects.requireNonNull(theater, "Theater must be provided");
        // Store the non-null screen reference.
        this.screen = Objects.requireNonNull(screen, "Screen must be provided");
        // Store the non-null scheduled start time.
        this.startTime = Objects.requireNonNull(startTime, "Start time must be provided");
        // Initialize the seat map preserving the supplied order for readability.
        this.seats = new LinkedHashMap<>();
        // Populate the seat map so booking logic can lookup by seat id.
        seatLayout.forEach(seat -> this.seats.put(seat.getSeatId(), seat));
        // Record the base pricing used during booking calculations.
        this.basePrice = basePrice;
    }

    // getShowId reveals the unique identifier for the show.
    public String getShowId() {
        return showId;
    }

    // getMovie returns the movie being screened.
    public Movie getMovie() {
        return movie;
    }

    // getTheater exposes the hosting theater.
    public Theater getTheater() {
        return theater;
    }

    // getScreen returns the physical screen assigned to the show.
    public Screen getScreen() {
        return screen;
    }

    // getStartTime reveals when the screening begins.
    public LocalDateTime getStartTime() {
        return startTime;
    }

    // getSeats provides access to the seat lookup map.
    public Map<String, Seat> getSeats() {
        return seats;
    }

    // getBasePrice returns the baseline ticket price.
    public double getBasePrice() {
        return basePrice;
    }

    // availableSeats filters out booked or blocked seats for availability listings.
    public List<Seat> availableSeats() {
        return seats.values().stream()
            .filter(seat -> seat.getStatus() == SeatStatus.AVAILABLE)
            .collect(Collectors.toList());
    }
}

