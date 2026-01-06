import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Demonstrates PlayO service scenarios.
 */
public class PlayODemo {

    public static void main(String[] args) {
        PlayOService service = new PlayOService(SampleData.createFacilities());

        System.out.println("=== PlayO Demo ===");

        service.registerUser("alice");
        service.registerUser("bob");

        System.out.println("\nFacilities offering football tomorrow 5-6pm:");
        List<Facility> facilities = service.listFacilitiesForSport(
            "Football",
            LocalDate.now().plusDays(1),
            LocalTime.of(17, 0),
            LocalTime.of(18, 0)
        );
        facilities.forEach(f -> System.out.println("- " + f.getName()));

        System.out.println("\nBooking football slot for Alice at Play Arena:");
        service.bookSlot(
            "alice",
            "facility-1",
            "Football",
            LocalDate.now().plusDays(1),
            LocalTime.of(17, 0),
            LocalTime.of(18, 0)
        );
        System.out.println("Slots after booking:");
        service.listAvailableSlots("facility-1", LocalDate.now().plusDays(1))
            .forEach(System.out::println);

        System.out.println("\nCreating match for Alice:");
        Match match = service.createMatch(
            "alice",
            "facility-1",
            "Football",
            LocalDate.now().plusDays(1),
            LocalTime.of(18, 0),
            LocalTime.of(19, 0),
            4
        );
        System.out.println("Match created: " + match.getId());

        System.out.println("\nBob joins the match:");
        service.joinMatch(match.getId(), "bob");
        System.out.println("Participants: " + service.listOpenMatches(
            java.util.Optional.of("Football"),
            java.util.Optional.empty(),
            java.util.Optional.of(LocalDate.now().plusDays(1))
        ));

        System.out.println("\n=== End Demo ===");
    }
}


