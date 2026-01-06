import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class providing preloaded facilities.
 */
public final class SampleData {

    private SampleData() {}

    public static List<Facility> createFacilities() {
        List<Facility> facilities = new ArrayList<>();

        List<SportSlot> playArenaSlots = List.of(
            new SportSlot("facility-1", "Football", LocalDate.now().plusDays(1),
                LocalTime.of(17, 0), LocalTime.of(18, 0)),
            new SportSlot("facility-1", "Football", LocalDate.now().plusDays(1),
                LocalTime.of(18, 0), LocalTime.of(19, 0)),
            new SportSlot("facility-1", "Badminton", LocalDate.now().plusDays(1),
                LocalTime.of(19, 0), LocalTime.of(20, 0))
        );
        facilities.add(new Facility("facility-1", "Play Arena", playArenaSlots));

        List<SportSlot> greenFieldSlots = List.of(
            new SportSlot("facility-2", "Tennis", LocalDate.now().plusDays(1),
                LocalTime.of(16, 0), LocalTime.of(17, 0)),
            new SportSlot("facility-2", "Football", LocalDate.now().plusDays(1),
                LocalTime.of(17, 0), LocalTime.of(18, 0))
        );
        facilities.add(new Facility("facility-2", "Greenfields", greenFieldSlots));

        return facilities;
    }
}


