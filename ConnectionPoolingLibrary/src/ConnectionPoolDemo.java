import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Demonstration and testing of the ConnectionPool library.
 * Shows various scenarios including normal operation, pool exhaustion, and concurrent access.
 */
public class ConnectionPoolDemo {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  CONNECTION POOL LIBRARY DEMO");
        System.out.println("========================================\n");
        
        // Run different test scenarios
        scenario1_BasicUsage();
        scenario2_PoolExhaustion();
        scenario3_ConcurrentAccess();
        scenario4_TimeoutHandling();
        
        System.out.println("\n========================================");
        System.out.println("  ALL SCENARIOS COMPLETED");
        System.out.println("========================================");
    }
    
    /**
     * SCENARIO 1: Basic usage - acquire and release connections
     */
    private static void scenario1_BasicUsage() {
        System.out.println("\n>>> SCENARIO 1: Basic Usage <<<\n");
        
        ConnectionPool pool = new ConnectionPool(2, 5, 3000);
        
        try {
            // Acquire a connection
            Connection conn1 = pool.getConnection();
            System.out.println("Pool Status: " + pool.getPoolStatus());
            
            // Use the connection
            conn1.executeQuery("SELECT * FROM users");
            
            // Acquire another connection
            Connection conn2 = pool.getConnection();
            System.out.println("Pool Status: " + pool.getPoolStatus());
            
            // Release connections
            pool.releaseConnection(conn1);
            pool.releaseConnection(conn2);
            
            System.out.println("Final Pool Status: " + pool.getPoolStatus());
            
        } catch (ConnectionPool.ConnectionPoolException e) {
            System.err.println("Error: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }
    
    /**
     * SCENARIO 2: Pool exhaustion - what happens when we exceed max pool size
     */
    private static void scenario2_PoolExhaustion() {
        System.out.println("\n>>> SCENARIO 2: Pool Exhaustion <<<\n");
        
        ConnectionPool pool = new ConnectionPool(1, 3, 2000); // Small pool
        List<Connection> connections = new ArrayList<>();
        
        try {
            // Try to acquire more connections than max size
            for (int i = 1; i <= 4; i++) {
                System.out.println("\nAttempting to acquire connection #" + i);
                try {
                    Connection conn = pool.getConnection();
                    connections.add(conn);
                    System.out.println("Success! Pool Status: " + pool.getPoolStatus());
                } catch (ConnectionPool.ConnectionPoolException e) {
                    System.err.println("Failed: " + e.getMessage());
                }
            }
            
            // Release one and try again
            if (!connections.isEmpty()) {
                System.out.println("\nReleasing one connection...");
                pool.releaseConnection(connections.remove(0));
                
                System.out.println("Trying to acquire again...");
                Connection conn = pool.getConnection();
                connections.add(conn);
                System.out.println("Success! Pool Status: " + pool.getPoolStatus());
            }
            
        } catch (ConnectionPool.ConnectionPoolException e) {
            System.err.println("Error: " + e.getMessage());
        } finally {
            // Clean up
            for (Connection conn : connections) {
                pool.releaseConnection(conn);
            }
            pool.shutdown();
        }
    }
    
    /**
     * SCENARIO 3: Concurrent access by multiple threads
     */
    private static void scenario3_ConcurrentAccess() {
        System.out.println("\n>>> SCENARIO 3: Concurrent Access <<<\n");
        
        ConnectionPool pool = new ConnectionPool(2, 5, 5000);
        ExecutorService executor = Executors.newFixedThreadPool(10);
        
        // Simulate 10 threads competing for connections
        for (int i = 1; i <= 10; i++) {
            final int taskId = i;
            executor.submit(() -> {
                try {
                    // Acquire connection
                    Connection conn = pool.getConnection();
                    
                    // Simulate work
                    conn.executeQuery("SELECT * FROM orders WHERE id=" + taskId);
                    Thread.sleep(500);
                    
                    // Release connection
                    pool.releaseConnection(conn);
                    
                } catch (ConnectionPool.ConnectionPoolException e) {
                    System.err.println("[Task-" + taskId + "] Error: " + e.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        
        // Wait for all tasks to complete
        executor.shutdown();
        try {
            executor.awaitTermination(30, TimeUnit.SECONDS);
            System.out.println("\nAll tasks completed. Final Pool Status: " + pool.getPoolStatus());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            pool.shutdown();
        }
    }
    
    /**
     * SCENARIO 4: Timeout handling
     */
    private static void scenario4_TimeoutHandling() {
        System.out.println("\n>>> SCENARIO 4: Timeout Handling <<<\n");
        
        ConnectionPool pool = new ConnectionPool(1, 2, 1000); // 1 second timeout
        
        try {
            // Acquire all available connections
            Connection conn1 = pool.getConnection();
            Connection conn2 = pool.getConnection();
            
            System.out.println("All connections acquired. Pool Status: " + pool.getPoolStatus());
            
            // Try to acquire one more (should timeout)
            System.out.println("\nTrying to acquire connection with 1 second timeout...");
            long startTime = System.currentTimeMillis();
            
            try {
                Connection conn3 = pool.getConnection();
                System.out.println("Unexpectedly succeeded!");
                pool.releaseConnection(conn3);
            } catch (ConnectionPool.ConnectionPoolException e) {
                long elapsed = System.currentTimeMillis() - startTime;
                System.err.println("Timeout occurred after " + elapsed + "ms: " + e.getMessage());
            }
            
            // Release connections
            pool.releaseConnection(conn1);
            pool.releaseConnection(conn2);
            
        } catch (ConnectionPool.ConnectionPoolException e) {
            System.err.println("Error: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }
}

