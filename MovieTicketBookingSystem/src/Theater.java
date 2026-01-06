// Import collection utilities for managing screens within a theater.
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Theater aggregates screens within a specific venue and city.
public class Theater {
    // theaterId uniquely identifies the theater entity.
    private final String theaterId;
    // name represents the friendly name displayed to users.
    private final String name;
    // city indicates where the theater operates.
    private final String city;
    // screens stores the collection of individual screens available at this theater.
    private final List<Screen> screens = new ArrayList<>();

    // Constructor establishes mandatory attributes when a theater is instantiated.
    public Theater(String theaterId, String name, String city) {
        // Validate the identifier to prevent blank values.
        if (theaterId == null || theaterId.isBlank()) {
            throw new IllegalArgumentException("Theater id must be provided");
        }
        // Assign the validated theater identifier.
        this.theaterId = theaterId;
        // Ensure we never create a theater without a name.
        this.name = Objects.requireNonNull(name, "Theater name must be provided");
        // Store the city to support geo-based filtering.
        this.city = Objects.requireNonNull(city, "City must be provided");
    }

    // getTheaterId exposes the immutable theater identifier.
    public String getTheaterId() {
        return theaterId;
    }

    // getName returns the display name of the theater.
    public String getName() {
        return name;
    }

    // getCity reveals the geographical location of the theater.
    public String getCity() {
        return city;
    }

    // getScreens allows read-only access to the registered screens.
    public List<Screen> getScreens() {
        return screens;
    }

    // addScreen appends a new screen to this theater after null validation.
    public void addScreen(Screen screen) {
        screens.add(Objects.requireNonNull(screen));
    }
}

