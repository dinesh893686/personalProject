import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Simple assertion-based tests for PlayO service.
 * Run with {@code java -ea PlayOTest}.
 */
public class PlayOTest {

    public static void main(String[] args) {
        PlayOTest test = new PlayOTest();
        System.out.println("Running PlayO tests...");
        test.testBooking();
        test.testMatchLifecycle();
        test.testOpenMatchFiltering();
        System.out.println("All PlayO tests passed.");
    }

    public void testBooking() {
        PlayOService service = new PlayOService(SampleData.createFacilities());
        service.registerUser("alice");

        LocalDate date = LocalDate.now().plusDays(1);
        service.bookSlot("alice", "facility-1", "Football", date,
            LocalTime.of(17, 0), LocalTime.of(18, 0));

        List<SportSlot> available = service.listAvailableSlots("facility-1", date);
        boolean stillContains = available.stream()
            .anyMatch(slot -> slot.getStartTime().equals(LocalTime.of(17, 0)) && slot.getSport().equalsIgnoreCase("Football"));
        assert !stillContains : "Booked slot should not be available";
    }

    public void testMatchLifecycle() {
        PlayOService service = new PlayOService(SampleData.createFacilities());
        service.registerUser("host");
        service.registerUser("guest");

        LocalDate date = LocalDate.now().plusDays(1);
        Match match = service.createMatch("host", "facility-1", "Football",
            date, LocalTime.of(18, 0), LocalTime.of(19, 0), 2);
        assert match.getParticipants().contains("host") : "Host should auto-join";

        service.joinMatch(match.getId(), "guest");
        assert match.getParticipants().contains("guest") : "Guest should join";
        assert match.getStatus() == Match.Status.CLOSED : "Match should close after reaching capacity";
    }

    public void testOpenMatchFiltering() {
        PlayOService service = new PlayOService(SampleData.createFacilities());
        service.registerUser("host");
        LocalDate date = LocalDate.now().plusDays(1);

        service.createMatch("host", "facility-1", "Football",
            date, LocalTime.of(18, 0), LocalTime.of(19, 0), 3);

        List<Match> matches = service.listOpenMatches(
            Optional.of("Football"),
            Optional.of("facility-1"),
            Optional.of(date)
        );
        assert matches.size() == 1 : "Expected one open match";
    }
}


