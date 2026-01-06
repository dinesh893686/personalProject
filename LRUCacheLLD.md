                   ┌────────────────────────────┐
                   │    LRUCache (Singleton)
                   │  - capacity: int
                   │  - cache: Map<K, Node>
                   │  - head, tail: Node (DoublyLinkedList)
                   │  - evictionPolicy (Strategy)
                   │-----------------------------------------
                   │  + getInstance()
                   │  + get(key)
                   │  + put(key, value)
                   │  + remove(key)
                   │  + clear()
                   └────────────────────────────┘
                                   │
                                   │ uses
                                   ▼
      ┌───────────────────────────────────────────┐
      │            Node (DoublyLinkedList)         │
      │ - key, value                                │
      │ - prev, next                                │
      │-------------------------------------------│
      │ + remove()                                  │
      │ + insertAfter(node)                        │
      └───────────────────────────────────────────┘
                                   │
                                   │ stores
                                   ▼
     ┌─────────────────────────────────────────────────────┐
     │              CacheEntry                              │
     │ - key, value                                         │
     │ - accessTime                                         │
     │ - accessCount                                        │
     │-----------------------------------------------------│
     │ + updateAccess()  (thread-safe, atomic)             │
     │ + getValue()                                         │
     └─────────────────────────────────────────────────────┘


         EvictionPolicy (abstract) ───────────────┐
     ┌───────────────────────┐             │ Strategy Pattern
     │ + evict(cache)        │◄────────────┘
     └───────────────────────┘
           ▲         ▲         ▲
   LRUEviction  LFUEviction  FIFOEviction
   Policy       Policy        Policy
   extends      extends        extends
   EvictionPolicy EvictionPolicy EvictionPolicy


                 CacheLoader (Strategy)
        ┌────────────────────────────────────────────┐
        │ + load(key)                               │
        └────────────────────────────────────────────┘
           ▲                           ▲
           │                           │
     DatabaseLoader      FileLoader
     (default)           (open for extension)


                  ┌────────────────────────────────┐
                  │    CacheStatistics             │
                  │ - hits, misses                  │
                  │ - evictions                     │
                  │ - hitRate                       │
                  │ - averageAccessTime             │
                  │--------------------------------│
                  │ immutable object               │
                  └────────────────────────────────┘


     Observer Pattern (for events like CACHE_EVICTION)
     ┌──────────────────────┐
     │ CacheSubject         │----> Multiple Observers
     │ + register(observer) │       (Metrics, Logger)
     │ + notify(event)      │
     └──────────────────────┘


Must-Say Design Talking Points (Super Short)
✅ Design Patterns Used


Singleton → LRUCache (one instance per cache)


Strategy Pattern → Eviction policy, Cache loading


Observer Pattern → Notify on eviction, cache miss


Decorator → Add-ons (TTL, size limits)



✅ Thread Safety


ConcurrentHashMap for cache storage


Synchronized doubly linked list operations


Atomic statistics counters


ReadWriteLock for concurrent reads



✅ OOD Principles


SRP → Each class has single responsibility


OCP → Add new eviction policy without modifying existing code


LSP → All eviction policies extend EvictionPolicy correctly


ISP → Separate interfaces: EvictionPolicy, CacheLoader


DIP → LRUCache depends on abstractions



✅ Extensibility


Add new eviction policy (LFU) → new EvictionPolicy


Add TTL support → TTLDecorator


Add cache warming → CacheWarmer


Add distributed cache → DistributedCacheAdapter


Add cache statistics → MetricsCollector



🏁 One-Sentence System Flow
Get request → check cache → if hit, move to head and return → if miss, load from CacheLoader → put in cache → if full, EvictionPolicy evicts → Observer notified → return value.

If you want, I can also give you a clean class diagram UML image or a 2-min verbal pitch for the interviewer.



