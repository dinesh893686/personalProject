# PlayO System – Interview Lead Q&A Guide

Use these prompts to probe a candidate’s understanding of the design and implementation. Suggested answers are included for quick reference.

---

## 1. How is double booking prevented?
**Ask:** “When two users try to book the same facility slot, what stops both bookings from succeeding?”

**Answer Hint:** Each `SportSlot` maintains a `bookedBy` field. `PlayOService.bookSlot` locates the slot and calls `slot.book(username)`, which throws if the slot is already booked. A simple synchronized block could be added around booking if concurrent threads are expected.

---

## 2. How are matches tied to facility slots?
**Ask:** “When creating a match, how do you ensure the facility/time actually exists?”

**Answer Hint:** `PlayOService.createMatch` searches the facility’s slot list for the given sport/date/time. If no slot matches, it throws `IllegalArgumentException`, preventing matches for non-existent or closed slots.

---

## 3. What data structures back the service?
**Ask:** “Describe the in-memory storage used for users, facilities, slots, and matches.”

**Answer Hint:** 
- `Map<String, User>` for users (username key).
- `Map<String, Facility>` for facilities (preloaded).
- Slots live inside each `Facility` as `List<SportSlot>`.
- `Map<String, Match>` stores active matches. Optional indices (e.g., sport → facility list) can be added for faster queries, but not required in the basic version.

---

## 4. How do you close a match automatically?
**Ask:** “What happens after a user joins a match and fills the last seat?”

**Answer Hint:** `Match.join` appends the username to the participants list and, if `participants.size() >= maxParticipants`, sets status to `CLOSED`. Subsequent join attempts throw `IllegalStateException`.

---

## 5. How do you prevent duplicate participation?
**Ask:** “If the same user clicks join twice, what happens?”

**Answer Hint:** `Match.join` checks `participants.contains(username)` and throws if the user already joined, ensuring each participant appears only once.

---

## 6. Query Capabilities
**Ask:** “List the queries you support for users looking for facilities or matches.”

**Answer Hint:** 
- `listFacilitiesForSport` (sport + date/time).
- `listAvailableSlots` (facility + date).
- `listOpenMatches` (optional filters for sport, facility, date).

---

## 7. Extensibility Discussion
**Ask:** “How would you evolve this in-memory system to support persistence or REST APIs?”

**Answer Hint:** Introduce repositories or DAOs backed by a database, keep service layer intact, expose endpoints (e.g., `/users`, `/facilities/{id}/slots`, `/matches`). For persistence you’d move from in-memory maps to JPA/Hibernate or JDBC.

---

## 8. Handling Cancellations or Pausing Matches
**Ask (bonus):** “How would you support canceling bookings or reopening matches?”

**Answer Hint:** 
- Add `cancelSlot` to reset `bookedBy`.
- Add `Match.reopen()` or allow manual removal of participants with status updates.

---

## 9. Concurrency Considerations
**Ask (bonus):** “What if two threads hit `bookSlot` simultaneously?”

**Answer Hint:** Wrap booking logic with synchronization (e.g., `synchronized(slot) { ... }`) or use a higher-level lock per facility/slot to avoid race conditions in a multi-threaded setting.

---

## 10. Validation Questions
**Ask:** “How do you validate inputs such as unknown users, facilities, or bogus match IDs?”

**Answer Hint:** Service methods call helper checks (`ensureUserExists`, `getFacilityOrThrow`, `getMatchOrThrow`) that throw `IllegalArgumentException` when IDs are unknown, ensuring early failure and clear error messages.

---

Keep this cheat sheet handy to drive insightful discussion and gauge the candidate’s depth of understanding.

