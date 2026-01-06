                   ┌────────────────────────────┐
                   │    RateLimiter (Singleton)
                   │  - rateLimitStrategy (Strategy)
                   │  - storage: RateLimitStorage
                   │  - config: RateLimitConfig
                   │-----------------------------------------
                   │  + getInstance()
                   │  + isAllowed(clientId, request)
                   │  + reset(clientId)
                   └────────────────────────────┘
                                   │
                                   │ uses
                                   ▼
      ┌───────────────────────────────────────────┐
      │         RateLimitStorage                   │
      │ - clientLimits: Map<String, ClientState>   │
      │ - storageType (enum)                       │
      │-------------------------------------------│
      │ + getClientState(clientId)                 │
      │ + updateClientState(clientId, state)       │
      │ + evictExpired()                           │
      └───────────────────────────────────────────┘
                                   │
                                   │ stores
                                   ▼
     ┌─────────────────────────────────────────────────────┐
     │              ClientState                           │
     │ - clientId, requestCount, windowStart              │
     │ - tokens (for TokenBucket)                         │
     │ - timestamps (for SlidingWindow)                   │
     │-----------------------------------------------------│
     │ + increment()  (thread-safe, atomic)               │
     │ + reset()                                           │
     └─────────────────────────────────────────────────────┘


         RateLimitStrategy (abstract) ───────────────┐
     ┌───────────────────────┐             │ Strategy Pattern
     │ + isAllowed(clientId) │◄────────────┘
     │ + reset(clientId)     │
     └───────────────────────┘
           ▲         ▲         ▲
   TokenBucket  SlidingWindow  FixedWindow
   Strategy      Strategy       Strategy
   extends       extends        extends
   Strategy      Strategy       Strategy


                 RateLimitConfig
        ┌────────────────────────────────────────────┐
        │ - maxRequests                              │
        │ - timeWindow (seconds)                     │
        │ - refillRate (for TokenBucket)             │
        │ - capacity (for TokenBucket)               │
        └────────────────────────────────────────────┘


                  ┌────────────────────────────────┐
                  │    RateLimitResult              │
                  │ - allowed (boolean)              │
                  │ - remainingRequests               │
                  │ - resetTime                       │
                  │ - retryAfter (seconds)           │
                  │--------------------------------│
                  │ immutable object               │
                  └────────────────────────────────┘


     Observer Pattern (for events like RATE_LIMIT_EXCEEDED)
     ┌──────────────────────┐
     │ RateLimitSubject     │----> Multiple Observers
     │ + register(observer) │       (Logger, Metrics, Alert)
     │ + notify(event)      │
     └──────────────────────┘


Must-Say Design Talking Points (Super Short)
✅ Design Patterns Used


Singleton → RateLimiter (one instance per service)


Strategy Pattern → TokenBucket, SlidingWindow, FixedWindow algorithms


Observer Pattern → Notify on rate limit exceeded


Decorator (optional) → Add rate limiting to existing APIs



✅ Thread Safety


ClientState uses AtomicInteger for requestCount


ConcurrentHashMap for client storage


Synchronized blocks for window reset operations


AtomicReference for token bucket refill



✅ OOD Principles


SRP → Each strategy handles one algorithm


OCP → Add new rate limiting algorithm without modifying existing code


LSP → All strategies implement RateLimitStrategy correctly


ISP → Separate interfaces: RateLimitStrategy, Storage


DIP → RateLimiter depends on Strategy abstraction



✅ Extensibility


Add new algorithm (LeakyBucket) → new Strategy implementation


Add distributed storage (Redis) → new Storage implementation


Add per-endpoint limits → extend Config


Add whitelist/blacklist → new Filter decorator



🏁 One-Sentence System Flow
Request arrives → RateLimiter checks Strategy → Strategy queries Storage for ClientState → Algorithm calculates if allowed → returns RateLimitResult → if exceeded, Observer notified.

If you want, I can also give you a clean class diagram UML image or a 2-min verbal pitch for the interviewer.



