import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;
import java.util.Optional;

/**
 * Represents a bookable slot within a facility for a specific sport.
 */
public class SportSlot {
    private final String facilityId;
    private final String sport;
    private final LocalDate date;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private String bookedBy; // username or null

    public SportSlot(String facilityId, String sport, LocalDate date, LocalTime startTime, LocalTime endTime) {
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("startTime must be before endTime");
        }
        this.facilityId = Objects.requireNonNull(facilityId, "facilityId must not be null");
        this.sport = Objects.requireNonNull(sport, "sport must not be null");
        this.date = Objects.requireNonNull(date, "date must not be null");
        this.startTime = Objects.requireNonNull(startTime, "startTime must not be null");
        this.endTime = Objects.requireNonNull(endTime, "endTime must not be null");
    }

    public String getFacilityId() {
        return facilityId;
    }

    public String getSport() {
        return sport;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public boolean isBooked() {
        return bookedBy != null;
    }

    public Optional<String> getBookedBy() {
        return Optional.ofNullable(bookedBy);
    }

    public void book(String username) {
        if (isBooked()) {
            throw new IllegalStateException("Slot already booked by " + bookedBy);
        }
        this.bookedBy = username;
    }

    public void release() {
        this.bookedBy = null;
    }

    @Override
    public String toString() {
        return "SportSlot{" +
            "facilityId='" + facilityId + '\'' +
            ", sport='" + sport + '\'' +
            ", date=" + date +
            ", startTime=" + startTime +
            ", endTime=" + endTime +
            ", bookedBy='" + bookedBy + '\'' +
            '}';
    }
}


