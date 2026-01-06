import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;

/**
 * Thread-safe connection pool implementation following the Object Pool pattern.
 * Maintains a bounded pool of reusable {@link Connection} objects and guards
 * multi-threaded access with blocking queues plus minimal locking for growth.
 */
public class ConnectionPool {
    private final int minPoolSize;
    private final int maxPoolSize;
    private final long timeoutMillis;
    
    /**
     * Thread-safe queue representing currently idle connections.
     * A {@link LinkedBlockingQueue} naturally handles wait/notify semantics.
     */
    private final BlockingQueue<Connection> availableConnections;
    
    /** Tracks every connection the pool has ever created for quick validation. */
    private final Set<Connection> allConnections;
    
    /** Maintains the subset of connections checked out at the moment. */
    private final Set<Connection> inUseConnections;
    
    /**
     * Constructor to initialize the connection pool
     * 
     * @param minPoolSize Minimum number of connections to maintain
     * @param maxPoolSize Maximum number of connections allowed
     * @param timeoutMillis Timeout in milliseconds for acquiring a connection
     */
    public ConnectionPool(int minPoolSize, int maxPoolSize, long timeoutMillis) {
        if (minPoolSize < 0 || maxPoolSize < minPoolSize) {
            throw new IllegalArgumentException(
                "Invalid pool size: min=" + minPoolSize + ", max=" + maxPoolSize
            );
        }
        
        this.minPoolSize = minPoolSize;
        this.maxPoolSize = maxPoolSize;
        this.timeoutMillis = timeoutMillis;
        
        this.availableConnections = new LinkedBlockingQueue<>(maxPoolSize);
        this.allConnections = ConcurrentHashMap.newKeySet();
        this.inUseConnections = ConcurrentHashMap.newKeySet();
        
        // Pre-create minimum connections so the pool is warm when first used.
        initializePool();
        
        System.out.println("ConnectionPool initialized: min=" + minPoolSize + 
                         ", max=" + maxPoolSize + ", timeout=" + timeoutMillis + "ms");
    }
    
    /**
     * Pre-creates minimum number of connections
     */
    private void initializePool() {
        for (int i = 0; i < minPoolSize; i++) {
            Connection connection = createNewConnection();
            availableConnections.offer(connection);
            allConnections.add(connection);
        }
    }
    
    /**
     * Creates a new connection object
     */
    private Connection createNewConnection() {
        Connection connection = new Connection();
        System.out.println("Created new " + connection);
        return connection;
    }
    
    /**
     * Retrieves a connection from the pool.
     * Waits up to timeoutMillis if no connection is available.
     * Creates new connection if pool hasn't reached maxPoolSize.
     * 
     * @return Available connection
     * @throws ConnectionPoolException if no connection available within timeout
     */
    public Connection getConnection() throws ConnectionPoolException {
        try {
            // Try to obtain a connection without waiting first to keep fast path cheap.
            Connection connection = availableConnections.poll();
            
            // If none are idle and capacity exists, create a fresh connection.
            if (connection == null && allConnections.size() < maxPoolSize) {
                synchronized (this) {
                    // Double-check within synchronized block to avoid double creation.
                    if (allConnections.size() < maxPoolSize) {
                        connection = createNewConnection();
                        allConnections.add(connection);
                    }
                }
            }
            
            // If still null, block up to timeout waiting for another thread to release one.
            if (connection == null) {
                System.out.println("[Thread-" + Thread.currentThread().getName() + 
                                 "] Waiting for connection (timeout=" + timeoutMillis + "ms)...");
                connection = availableConnections.poll(timeoutMillis, TimeUnit.MILLISECONDS);
            }
            
            // If timeout elapsed, communicate the exhaustion to the caller.
            if (connection == null) {
                throw new ConnectionPoolException(
                    "Failed to acquire connection within " + timeoutMillis + "ms. " +
                    "Pool exhausted: " + getPoolStatus()
                );
            }
            
            // Mark the connection as leased and record the state transition.
            connection.setStatus(Connection.ConnectionStatus.IN_USE);
            inUseConnections.add(connection);
            connection.connect();
            
            System.out.println("[Thread-" + Thread.currentThread().getName() + 
                             "] Acquired " + connection);
            
            return connection;
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ConnectionPoolException("Interrupted while waiting for connection", e);
        }
    }
    
    /**
     * Returns a connection back to the pool
     * 
     * @param connection The connection to release
     * @throws IllegalArgumentException if connection is null or not from this pool
     */
    public void releaseConnection(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("Cannot release null connection");
        }
        
        if (!allConnections.contains(connection)) {
            throw new IllegalArgumentException(
                "Connection " + connection.getId() + " does not belong to this pool"
            );
        }
        
        if (!inUseConnections.contains(connection)) {
            System.out.println("[WARNING] Connection-" + connection.getId() + 
                             " was not in use. Possible double release.");
            return;
        }
        
        // Disconnect and mark as available
        connection.disconnect();
        connection.setStatus(Connection.ConnectionStatus.AVAILABLE);
        inUseConnections.remove(connection);
        
        // Return to pool; offer never blocks for bounded queue if capacity exists.
        boolean added = availableConnections.offer(connection);
        if (!added) {
            System.err.println("[ERROR] Failed to return connection to pool. Pool might be full.");
        }
        
        System.out.println("[Thread-" + Thread.currentThread().getName() + 
                         "] Released " + connection);
    }
    
    /**
     * Returns the current status of the connection pool
     * 
     * @return PoolStatus object containing pool statistics
     */
    public PoolStatus getPoolStatus() {
        return new PoolStatus(
            allConnections.size(),
            inUseConnections.size(),
            availableConnections.size()
        );
    }
    
    /**
     * Shuts down the pool and closes all connections
     */
    public synchronized void shutdown() {
        System.out.println("\n=== Shutting down connection pool ===");
        
        // Close all connections
        for (Connection connection : allConnections) {
            if (connection.getStatus() == Connection.ConnectionStatus.IN_USE) {
                connection.disconnect();
            }
        }
        
        availableConnections.clear();
        inUseConnections.clear();
        allConnections.clear();
        
        System.out.println("Connection pool shut down successfully");
    }
    
    /**
     * Inner class to represent pool status
     */
    public static class PoolStatus {
        private final int totalConnections;
        private final int inUseConnections;
        private final int availableConnections;
        
        public PoolStatus(int total, int inUse, int available) {
            this.totalConnections = total;
            this.inUseConnections = inUse;
            this.availableConnections = available;
        }
        
        public int getTotalConnections() {
            return totalConnections;
        }
        
        public int getInUseConnections() {
            return inUseConnections;
        }
        
        public int getAvailableConnections() {
            return availableConnections;
        }
        
        @Override
        public String toString() {
            return toSummaryString();
        }

        /**
         * Returns a human-readable summary that aligns with the sample expectations.
         */
        public String toSummaryString() {
            return "{ total: " + totalConnections
                + ", inUse: " + inUseConnections
                + ", available: " + availableConnections + " }";
        }
    }
    
    /**
     * Custom exception for connection pool errors
     */
    public static class ConnectionPoolException extends Exception {
        public ConnectionPoolException(String message) {
            super(message);
        }
        
        public ConnectionPoolException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}

