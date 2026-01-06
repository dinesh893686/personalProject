# Parking Lot System
- I use `PriorityQueue` per vehicle type so the nearest slot (lowest floor then slot number) always comes out first without scanning all slots.
- `ParkingLot` calls the queue, assigns the slot, removes it, and returns a ticket; `unpark` puts the slot back and adds revenue.
- `ParkingSlot` has guards to stop double assignment, so state stays clean.
- Demo runs three flows: basic parking/unparking, multi-floor selection, revenue tracking.

# Connection Pooling Library
- I use a `LinkedBlockingQueue` for available connections so threads can block/wake automatically and no custom wait/notify is needed.
- `ConcurrentHashMap.newKeySet()` tracks in-use and all connections to prevent double release and to cap the pool size.
- `getConnection` tries fast poll, then creates if below max, then waits with timeout; `releaseConnection` disconnects, marks available, and offers back.
- Demo covers basic use, exhaustion, concurrency, and timeout behaviors.

# Recommendation Engine System
- I keep co-purchase data in a `Map<String, List<String>>` for O(1) lookup.
- I aggregate scores with a frequency strategy that returns a `Map<String, Double>`; I chose doubles so future weights can be applied without refactoring.
- I sort results by score descending and product id ascending, ensuring deterministic recommendations; `PriorityQueue` was not needed because sorting the filtered list keeps the flow simple.
- Tests mirror each acceptance case and verify tie-breaking plus missing-product handling.

# Rate Limiter System
- `PolicyRegistry` stores which policy applies to users/resources so the core stays modular.
- `FixedWindowPolicy` uses per-key locks and a simple counter; reset happens when the window expires.
- `TokenBucketPolicy` maintains tokens and last refill time; I use doubles so fractional refill works.
- `QuotaManager` pulls the relevant policies and short-circuits to false if any denies; combined enforcement is handled without extra flags.
- I inject `TimeProvider` so mock time can drive tests without sleeps.

