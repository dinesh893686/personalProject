# Connection Pooling Library

A thread-safe, production-ready connection pooling library implementation in Java.

## 📚 **What is Connection Pooling?**

Connection pooling is a design pattern used to manage and reuse database/network connections efficiently. Instead of creating a new connection for each request (which is expensive), we maintain a pool of reusable connections.

### **Benefits:**
- ⚡ **Performance**: Reusing connections is much faster than creating new ones
- 💰 **Resource Efficiency**: Limited number of connections reduces resource consumption
- 🎯 **Scalability**: Better handling of concurrent requests
- 🛡️ **Stability**: Prevents resource exhaustion by limiting max connections

---

## 🏗️ **Architecture**

### **Components:**

1. **Connection** - Represents a single connection
   - Has unique ID
   - Tracks status (AVAILABLE or IN_USE)
   - Simulates connect/disconnect operations

2. **ConnectionPool** - Manages the pool
   - Maintains min/max pool sizes
   - Thread-safe operations
   - Handles timeouts
   - Tracks pool statistics

3. **Data Structures Used:**
   - `BlockingQueue<Connection>` - Stores available connections
   - `ConcurrentHashMap.newKeySet()` - Tracks all/in-use connections
   - Thread-safe collections for concurrent access

---

## 🔑 **Key Features**

### **1. Configurable Pool Sizes**
```java
ConnectionPool pool = new ConnectionPool(
    minPoolSize: 2,    // Pre-create 2 connections
    maxPoolSize: 10,   // Maximum 10 connections
    timeoutMillis: 5000 // Wait up to 5 seconds
);
```

### **2. Thread-Safe Operations**
- Multiple threads can safely acquire/release connections
- Uses `BlockingQueue` for thread-safe waiting
- `ConcurrentHashMap` for tracking connections

### **3. Smart Connection Management**
- Pre-creates minimum connections on initialization
- Dynamically creates new connections up to max size
- Reuses released connections

### **4. Timeout Handling**
- If no connection available, waits up to specified timeout
- Throws exception if still unavailable

### **5. Pool Monitoring**
```java
PoolStatus status = pool.getPoolStatus();
System.out.println("Total: " + status.getTotalConnections());
System.out.println("In Use: " + status.getInUseConnections());
System.out.println("Available: " + status.getAvailableConnections());
```

---

## 💻 **Usage**

### **Basic Usage:**
```java
// Create pool
ConnectionPool pool = new ConnectionPool(2, 5, 3000);

try {
    // Get connection
    Connection conn = pool.getConnection();
    
    // Use connection
    conn.executeQuery("SELECT * FROM users");
    
    // Release connection back to pool
    pool.releaseConnection(conn);
    
} catch (ConnectionPoolException e) {
    System.err.println("Error: " + e.getMessage());
} finally {
    pool.shutdown(); // Cleanup
}
```

### **Concurrent Usage:**
```java
ExecutorService executor = Executors.newFixedThreadPool(10);

for (int i = 0; i < 10; i++) {
    executor.submit(() -> {
        try {
            Connection conn = pool.getConnection();
            conn.executeQuery("SELECT * FROM orders");
            pool.releaseConnection(conn);
        } catch (ConnectionPoolException e) {
            // Handle error
        }
    });
}
```

---

## 🚀 **How to Run**

### **Compile:**
```bash
cd /Users/dineshs/Desktop/personalProject/ConnectionPoolingLibrary/src
javac *.java
```

### **Run Demo:**
```bash
java ConnectionPoolDemo
```

The demo runs 4 scenarios:
1. ✅ Basic Usage - Simple acquire/release
2. ⚠️ Pool Exhaustion - What happens when pool is full
3. 🔀 Concurrent Access - Multiple threads competing
4. ⏱️ Timeout Handling - Waiting for connections

---

## 🧠 **Thread Safety Techniques Used**

### **1. BlockingQueue**
```java
private final BlockingQueue<Connection> availableConnections;
```
- Thread-safe queue that blocks when empty
- `poll(timeout)` waits for connection to become available
- No manual synchronization needed for queue operations

### **2. ConcurrentHashMap.newKeySet()**
```java
private final Set<Connection> allConnections = ConcurrentHashMap.newKeySet();
```
- Thread-safe Set implementation
- No ConcurrentModificationException
- Efficient for tracking connections

### **3. Synchronized Block**
```java
synchronized (this) {
    if (allConnections.size() < maxPoolSize) {
        // Create new connection
    }
}
```
- Used only for creating new connections
- Double-checked locking pattern
- Minimizes synchronized scope

---

## 🎯 **Interview Questions & Answers**

### **Basic Level:**

**Q1: Why do we need connection pooling?**
- Creating connections is expensive (time & resources)
- Pooling allows reuse, improving performance
- Prevents resource exhaustion by limiting max connections
- Better scalability under high load

**Q2: What's the difference between minPoolSize and maxPoolSize?**
- `minPoolSize`: Connections pre-created at startup (always available)
- `maxPoolSize`: Maximum connections that can exist
- Example: min=2, max=10 means 2 pre-created, can grow to 10 on demand

**Q3: What happens if all connections are in use?**
- New requests wait up to `timeoutMillis`
- If connection becomes available within timeout, it's returned
- If timeout expires, `ConnectionPoolException` is thrown

### **Intermediate Level:**

**Q4: How do you ensure thread safety in the connection pool?**
Three approaches:
1. **BlockingQueue** - Thread-safe queue with built-in waiting
2. **ConcurrentHashMap.newKeySet()** - Thread-safe Set
3. **Synchronized blocks** - For critical sections like creating connections

**Q5: What data structure do you use for the pool? Why?**
- **BlockingQueue** (LinkedBlockingQueue)
- Reasons:
  - Built-in thread safety
  - Blocking wait with timeout (`poll(timeout)`)
  - FIFO ordering (fair distribution)
  - Efficient for producer-consumer pattern

**Q6: How do you prevent connection leaks?**
- Track connections in `inUseConnections` Set
- Validate connection belongs to pool before release
- Warn on double-release attempts
- Could add: timeout-based cleanup thread to reclaim stuck connections

### **Advanced Level:**

**Q7: What's the time complexity of getConnection() and releaseConnection()?**
- **getConnection()**: 
  - O(1) for `poll()` from BlockingQueue
  - O(1) for adding to `inUseConnections` Set
  - Overall: **O(1)** average case
  
- **releaseConnection()**:
  - O(1) for `offer()` to BlockingQueue
  - O(1) for removing from Set
  - Overall: **O(1)**

**Q8: How would you implement connection validation (health check)?**
```java
public boolean validateConnection(Connection conn) {
    try {
        conn.executeQuery("SELECT 1"); // Ping query
        return true;
    } catch (Exception e) {
        return false;
    }
}

// In getConnection():
Connection conn = availableConnections.poll();
if (conn != null && !validateConnection(conn)) {
    // Create new connection to replace bad one
    conn = createNewConnection();
}
```

**Q9: How would you implement connection idle timeout?**
```java
// Add in Connection class:
private long lastUsedTimestamp;

// Add background thread in ConnectionPool:
private void startIdleConnectionCleaner() {
    ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    scheduler.scheduleAtFixedRate(() -> {
        long now = System.currentTimeMillis();
        for (Connection conn : availableConnections) {
            if (now - conn.getLastUsedTimestamp() > IDLE_TIMEOUT) {
                if (allConnections.size() > minPoolSize) {
                    removeConnection(conn);
                }
            }
        }
    }, 60, 60, TimeUnit.SECONDS);
}
```

**Q10: What are the tradeoffs between BlockingQueue vs Semaphore for implementation?**

**BlockingQueue (Current Implementation):**
- ✅ Stores actual connections
- ✅ FIFO ordering (fairness)
- ✅ Built-in timeout support
- ✅ Simple to understand

**Semaphore Alternative:**
```java
private final Semaphore semaphore;
private final List<Connection> connections;

public Connection getConnection() throws InterruptedException {
    semaphore.acquire(); // Wait for permit
    synchronized (connections) {
        return connections.remove(0);
    }
}
```
- ✅ More flexible (just counts permits)
- ✅ Can implement priority/fairness policies
- ❌ Need separate data structure for connections
- ❌ More complex to implement correctly

**Q11: How would you handle connection pool monitoring/metrics?**
```java
public class PoolMetrics {
    private final AtomicLong totalAcquired = new AtomicLong(0);
    private final AtomicLong totalReleased = new AtomicLong(0);
    private final AtomicLong timeoutErrors = new AtomicLong(0);
    
    // Track average wait time
    private final ConcurrentLinkedQueue<Long> waitTimes = new ConcurrentLinkedQueue<>();
    
    public void recordAcquisition(long waitTimeMs) {
        totalAcquired.incrementAndGet();
        waitTimes.offer(waitTimeMs);
    }
}
```

---

## 🔍 **Advanced Topics for Discussion**

### **1. Connection Validation**
- Ping connections before returning from pool
- Remove stale/broken connections
- Health check queries

### **2. Connection Lifecycle**
- Max lifetime for connections
- Idle timeout (close unused connections)
- Automatic connection refresh

### **3. Monitoring & Metrics**
- Track acquisition times
- Monitor pool exhaustion events
- Alert on high wait times

### **4. Graceful Shutdown**
- Wait for in-use connections
- Timeout for shutdown
- Force close if needed

### **5. Dynamic Pool Sizing**
- Shrink pool during low traffic
- Grow pool during high traffic
- Auto-tuning based on metrics

---

## 📊 **Real-World Examples**

### **Popular Connection Pools:**
1. **HikariCP** (Java) - Fastest JDBC connection pool
2. **Apache Commons DBCP** - Apache's database connection pool
3. **C3P0** - Mature connection pooling library
4. **Tomcat JDBC Pool** - Part of Apache Tomcat

### **Used By:**
- All major databases (MySQL, PostgreSQL, Oracle)
- Web servers (Tomcat, Jetty)
- Microservices (Spring Boot default: HikariCP)
- Redis clients, MongoDB drivers, etc.

---

## 🎓 **Learning Takeaways**

1. **Design Pattern**: Object Pool pattern
2. **Concurrency**: BlockingQueue, ConcurrentHashMap, Synchronization
3. **Resource Management**: Lifecycle, validation, cleanup
4. **Performance**: Trade-offs between simplicity and optimization
5. **Production Concerns**: Monitoring, timeouts, error handling

---

## 📝 **Practice Exercises**

1. Add connection validation (health checks)
2. Implement connection idle timeout
3. Add metrics (total acquired, wait times)
4. Implement priority-based connection acquisition
5. Add graceful shutdown with timeout
6. Create a wrapper for automatic try-with-resources
7. Implement dynamic pool resizing

---

## 🏆 **Testing Checklist**

- ✅ Basic acquire/release
- ✅ Pool exhaustion handling
- ✅ Concurrent access (multiple threads)
- ✅ Timeout handling
- ✅ Invalid connection handling
- ✅ Double-release prevention
- ✅ Pool statistics accuracy
- ✅ Graceful shutdown

Good luck with your interview! 🚀

