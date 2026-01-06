// Import Objects utility for defensive null checks.
import java.util.Objects;

// Screen represents an auditorium within a theater.
public class Screen {
    // screenId uniquely identifies the screen inside the system.
    private final String screenId;
    // name holds a friendly label such as "IMAX" or "Screen 2".
    private final String name;
    // capacity records the maximum number of seats available.
    private final int capacity;

    // Constructor attaches the immutable attributes of a screen.
    public Screen(String screenId, String name, int capacity) {
        // Validate that the identifier is present.
        if (screenId == null || screenId.isBlank()) {
            throw new IllegalArgumentException("Screen id must be provided");
        }
        // Persist the unique identifier.
        this.screenId = screenId;
        // Store the non-null screen name.
        this.name = Objects.requireNonNull(name, "Screen name must be provided");
        // Save the seating capacity for availability checks.
        this.capacity = capacity;
    }

    // getScreenId exposes the immutable screen identifier.
    public String getScreenId() {
        return screenId;
    }

    // getName returns the user-facing name for the screen.
    public String getName() {
        return name;
    }

    // getCapacity enables caller to review seating limits.
    public int getCapacity() {
        return capacity;
    }

    // toString offers a readable representation for debugging or logging.
    @Override
    public String toString() {
        return "Screen{" +
            "screenId='" + screenId + '\'' +
            ", name='" + name + '\'' +
            ", capacity=" + capacity +
            '}';
    }
}

