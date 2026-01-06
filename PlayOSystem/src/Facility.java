import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents a sports facility offering multiple slots across sports.
 */
public class Facility {
    private final String id;
    private final String name;
    private final List<SportSlot> slots;

    public Facility(String id, String name, List<SportSlot> slots) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.slots = new ArrayList<>(Objects.requireNonNull(slots, "slots must not be null"));
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<SportSlot> getSlots() {
        return Collections.unmodifiableList(slots);
    }

    @Override
    public String toString() {
        return "Facility{" +
            "id='" + id + '\'' +
            ", name='" + name + '\'' +
            ", slots=" + slots +
            '}';
    }
}


