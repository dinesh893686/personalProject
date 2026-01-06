import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

// SeatLockManager encapsulates fine-grained locking for seats to make bookings thread-safe.
public class SeatLockManager {
    // locksBySeat maintains a dedicated lock per seat identifier.
    private final Map<String, ReentrantLock> locksBySeat = new ConcurrentHashMap<>();

    // lockSeats acquires locks in a consistent sorted order to avoid deadlocks.
    public void lockSeats(List<String> seatIds) {
        // sortedIds enforces deterministic locking sequence across threads.
        List<String> sortedIds = new ArrayList<>(seatIds);
        Collections.sort(sortedIds);
        // acquired keeps track of locks already obtained so we can release on failure.
        List<ReentrantLock> acquired = new ArrayList<>();
        try {
            for (String seatId : sortedIds) {
                // lock represents the per-seat lock stored in the concurrent map.
                ReentrantLock lock = locksBySeat.computeIfAbsent(seatId, key -> new ReentrantLock());
                // lock.lock() blocks until the lock is available, ensuring mutual exclusion.
                lock.lock();
                // record the acquired lock for eventual release.
                acquired.add(lock);
            }
        } catch (RuntimeException ex) {
            // On error, release any locks we already hold before bubbling the exception upward.
            releaseLocks(acquired);
            throw ex;
        }
    }

    // unlockSeats releases all locks associated with the provided seat identifiers.
    public void unlockSeats(List<String> seatIds) {
        // locks collects the concrete lock instances tied to each seat id.
        List<ReentrantLock> locks = new ArrayList<>();
        for (String seatId : seatIds) {
            ReentrantLock lock = locksBySeat.get(seatId);
            if (lock != null) {
                locks.add(lock);
            }
        }
        // releaseLocks iterates through the matching lock instances and calls unlock safely.
        releaseLocks(locks);
    }

    // releaseLocks centralizes the unlock loop and guards against IllegalMonitorStateException.
    private void releaseLocks(List<ReentrantLock> locks) {
        for (ReentrantLock lock : locks) {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}

