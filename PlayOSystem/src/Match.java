import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents an open community match.
 */
public class Match {
    public enum Status { OPEN, CLOSED }

    private final String id;
    private final String facilityId;
    private final String sport;
    private final LocalDate date;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final int maxParticipants;
    private final List<String> participants = new ArrayList<>();
    private Status status = Status.OPEN;

    public Match(String id, String facilityId, String sport, LocalDate date,
                 LocalTime startTime, LocalTime endTime, int maxParticipants, String hostUser) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.facilityId = Objects.requireNonNull(facilityId, "facilityId must not be null");
        this.sport = Objects.requireNonNull(sport, "sport must not be null");
        this.date = Objects.requireNonNull(date, "date must not be null");
        this.startTime = Objects.requireNonNull(startTime, "startTime must not be null");
        this.endTime = Objects.requireNonNull(endTime, "endTime must not be null");
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("startTime must be before endTime");
        }
        if (maxParticipants <= 0) {
            throw new IllegalArgumentException("maxParticipants must be positive");
        }
        this.maxParticipants = maxParticipants;
        join(hostUser);
    }

    public String getId() {
        return id;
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

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public List<String> getParticipants() {
        return Collections.unmodifiableList(participants);
    }

    public Status getStatus() {
        return status;
    }

    public boolean isOpen() {
        return status == Status.OPEN;
    }

    public void join(String username) {
        if (!isOpen()) {
            throw new IllegalStateException("Match is closed for joining");
        }
        if (participants.contains(username)) {
            throw new IllegalStateException("User already joined match");
        }
        participants.add(username);
        if (participants.size() >= maxParticipants) {
            status = Status.CLOSED;
        }
    }

    @Override
    public String toString() {
        return "Match{" +
            "id='" + id + '\'' +
            ", facilityId='" + facilityId + '\'' +
            ", sport='" + sport + '\'' +
            ", date=" + date +
            ", startTime=" + startTime +
            ", endTime=" + endTime +
            ", maxParticipants=" + maxParticipants +
            ", participants=" + participants +
            ", status=" + status +
            '}';
    }
}


