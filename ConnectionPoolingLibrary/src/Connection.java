import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a simulated reusable connection.
 * Each instance carries a unique identifier, a status flag, and a timestamp
 * capturing when it was last used. In real systems this would wrap an actual
 * database or network resource.
 */
public class Connection {

    /**
     * Thread-safe counter that guarantees every connection receives a distinct id.
     */
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger(0);

    /** Unique numeric identifier for debugging/logging. */
    private final int id;
    /** Tracks whether the connection is currently leased by a client. */
    private ConnectionStatus status;
    /** Captures the timestamp of the last state change for idle-time checks. */
    private long lastUsedTimestamp;

    /** Describes the lifecycle states a connection can be in. */
    public enum ConnectionStatus {
        AVAILABLE,
        IN_USE
    }

    /**
     * Creates a brand-new connection with a unique id marked as available.
     * The timestamp is initialized so idle-time based features can reason about it later.
     */
    public Connection() {
        this.id = ID_GENERATOR.incrementAndGet();
        this.status = ConnectionStatus.AVAILABLE;
        this.lastUsedTimestamp = System.currentTimeMillis();
    }

    /**
     * Marks the connection as actively in use and records the usage timestamp.
     * In a real implementation this is where the physical handle would be opened.
     */
    public void connect() {
        System.out.println("[Connection-" + id + "] Establishing connection...");
        this.status = ConnectionStatus.IN_USE;
        this.lastUsedTimestamp = System.currentTimeMillis();
    }
    
    /**
     * Marks the connection as available again and updates the timestamp.
     * A real system would perform the light-weight reset or cleanup here.
     */
    public void disconnect() {
        System.out.println("[Connection-" + id + "] Disconnecting...");
        this.status = ConnectionStatus.AVAILABLE;
        this.lastUsedTimestamp = System.currentTimeMillis();
    }

    /**
     * Simulates work done by the connection. The guard ensures only active
     * connections are allowed to execute commands which helps detect misuse.
     */
    public void executeQuery(String query) {
        if (status != ConnectionStatus.IN_USE) {
            throw new IllegalStateException("Connection must be IN_USE to execute queries");
        }
        System.out.println("[Connection-" + id + "] Executing: " + query);
        // Simulate query execution latency to make the demo timelines realistic.
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** Exposes connection id for logging and equality checks. */
    public int getId() {
        return id;
    }

    /** Returns the current lifecycle state. */
    public ConnectionStatus getStatus() {
        return status;
    }

    /** Allows the pool to transition the connection between states. */
    public void setStatus(ConnectionStatus status) {
        this.status = status;
    }

    /** Exposes the last-used timestamp for idle connection management. */
    public long getLastUsedTimestamp() {
        return lastUsedTimestamp;
    }

    @Override
    public String toString() {
        return "Connection{id=" + id + ", status=" + status + "}";
    }
}

