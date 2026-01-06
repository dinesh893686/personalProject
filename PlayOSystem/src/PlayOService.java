import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Core service implementing booking and match logic using in-memory storage.
 */
public class PlayOService {

    private final Map<String, User> users = new HashMap<>();
    private final Map<String, Facility> facilities = new HashMap<>();
    private final Map<String, Match> matches = new HashMap<>();

    public PlayOService(List<Facility> preloadedFacilities) {
        for (Facility facility : preloadedFacilities) {
            facilities.put(facility.getId(), facility);
        }
    }

    // --- User management ---

    public User registerUser(String username) {
        if (users.containsKey(username)) {
            throw new IllegalArgumentException("Username already exists: " + username);
        }
        User user = new User(username);
        users.put(username, user);
        return user;
    }

    // --- Facility & Slot queries ---

    public List<Facility> listFacilitiesForSport(String sport, LocalDate date, LocalTime start, LocalTime end) {
        return facilities.values().stream()
            .filter(facility -> facility.getSlots().stream()
                .anyMatch(slot -> slot.getSport().equalsIgnoreCase(sport)
                    && slot.getDate().equals(date)
                    && slot.getStartTime().equals(start)
                    && slot.getEndTime().equals(end)
                    && !slot.isBooked()))
            .sorted(Comparator.comparing(Facility::getName))
            .collect(Collectors.toList());
    }

    public List<SportSlot> listAvailableSlots(String facilityId, LocalDate date) {
        Facility facility = getFacilityOrThrow(facilityId);
        return facility.getSlots().stream()
            .filter(slot -> slot.getDate().equals(date) && !slot.isBooked())
            .sorted(Comparator.comparing(SportSlot::getSport)
                .thenComparing(SportSlot::getStartTime))
            .collect(Collectors.toList());
    }

    // --- Slot booking ---

    public SportSlot bookSlot(String username, String facilityId, String sport,
                              LocalDate date, LocalTime start, LocalTime end) {
        ensureUserExists(username);
        Facility facility = getFacilityOrThrow(facilityId);

        Optional<SportSlot> slotOpt = facility.getSlots().stream()
            .filter(slot -> slot.getSport().equalsIgnoreCase(sport)
                && slot.getDate().equals(date)
                && slot.getStartTime().equals(start)
                && slot.getEndTime().equals(end))
            .findFirst();

        SportSlot slot = slotOpt.orElseThrow(() ->
            new IllegalArgumentException("No matching slot found"));

        slot.book(username);
        return slot;
    }

    // --- Match management ---

    public Match createMatch(String hostUser, String facilityId, String sport,
                             LocalDate date, LocalTime start, LocalTime end, int maxParticipants) {
        ensureUserExists(hostUser);
        Facility facility = getFacilityOrThrow(facilityId);

        // Ensure slot exists (optional check)
        facility.getSlots().stream()
            .filter(slot -> slot.getSport().equalsIgnoreCase(sport)
                && slot.getDate().equals(date)
                && slot.getStartTime().equals(start)
                && slot.getEndTime().equals(end))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Slot not found for match creation"));

        String matchId = UUID.randomUUID().toString();
        Match match = new Match(matchId, facilityId, sport, date, start, end, maxParticipants, hostUser);
        matches.put(matchId, match);
        return match;
    }

    public Match joinMatch(String matchId, String username) {
        ensureUserExists(username);
        Match match = getMatchOrThrow(matchId);
        match.join(username);
        return match;
    }

    public List<Match> listOpenMatches(Optional<String> sport, Optional<String> facilityId,
                                       Optional<LocalDate> date) {
        return matches.values().stream()
            .filter(Match::isOpen)
            .filter(match -> sport.map(s -> match.getSport().equalsIgnoreCase(s)).orElse(true))
            .filter(match -> facilityId.map(f -> match.getFacilityId().equals(f)).orElse(true))
            .filter(match -> date.map(d -> match.getDate().equals(d)).orElse(true))
            .sorted(Comparator.comparing(Match::getDate)
                .thenComparing(Match::getStartTime))
            .collect(Collectors.toList());
    }

    // --- Helpers ---

    private Facility getFacilityOrThrow(String facilityId) {
        Facility facility = facilities.get(facilityId);
        if (facility == null) {
            throw new IllegalArgumentException("Unknown facility id: " + facilityId);
        }
        return facility;
    }

    private Match getMatchOrThrow(String matchId) {
        Match match = matches.get(matchId);
        if (match == null) {
            throw new IllegalArgumentException("Unknown match id: " + matchId);
        }
        return match;
    }

    private void ensureUserExists(String username) {
        if (!users.containsKey(username)) {
            throw new IllegalArgumentException("Unknown user: " + username);
        }
    }
}


