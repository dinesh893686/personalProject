                   ┌────────────────────────────┐
                   │    Logger (Singleton)
                   │  - logLevel: LogLevel
                   │  - handlers: List<LogHandler>
                   │  - filters: List<LogFilter>
                   │  - formatter: LogFormatter (Strategy)
                   │-----------------------------------------
                   │  + getInstance()
                   │  + log(level, message, metadata)
                   │  + addHandler(handler)
                   │  + addFilter(filter)
                   └────────────────────────────┘
                                   │
                                   │ uses
                                   ▼
      ┌───────────────────────────────────────────┐
      │            LogHandler (abstract)          │
      │ - logLevel                                 │
      │ - formatter                                │
      │-------------------------------------------│
      │ + handle(logRecord)                        │
      │ + flush()                                  │
      └───────────────────────────────────────────┘
                                   │
                                   │ implements
                                   ▼
     ┌─────────────────────────────────────────────────────┐
     │              FileHandler                              │
     │ - filePath, maxFileSize                              │
     │ - rotationPolicy (Strategy)                         │
     │-----------------------------------------------------│
     │ + handle()  (thread-safe, synchronized)            │
     │ + rotate()                                          │
     └─────────────────────────────────────────────────────┘
                                   │
                                   │
     ┌─────────────────────────────────────────────────────┐
     │              ConsoleHandler                         │
     │ - outputStream                                       │
     │-----------------------------------------------------│
     │ + handle()  (thread-safe)                         │
     └─────────────────────────────────────────────────────┘


         LogFilter (abstract) ───────────────┐
     ┌───────────────────────┐             │ Strategy Pattern
     │ + filter(logRecord)   │◄────────────┘
     └───────────────────────┘
           ▲         ▲         ▲
   LevelFilter  RegexFilter  TimeFilter
   extends      extends       extends
   LogFilter    LogFilter     LogFilter


                 LogFormatter (Strategy)
        ┌────────────────────────────────────────────┐
        │ + format(logRecord)                        │
        └────────────────────────────────────────────┘
           ▲                           ▲
           │                           │
     JSONFormatter          PlainTextFormatter
     (default)              (open for extension)


                  ┌────────────────────────────────┐
                  │      LogRecord                  │
                  │ - level                          │
                  │ - message                        │
                  │ - timestamp                      │
                  │ - threadId                       │
                  │ - metadata: Map<String, Object>   │
                  │--------------------------------│
                  │ immutable object               │
                  └────────────────────────────────┘


                  LogLevel (enum)
        ┌────────────────────────────────────────────┐
        │ DEBUG, INFO, WARN, ERROR, FATAL          │
        └────────────────────────────────────────────┘


     Observer Pattern (for events like LOG_ROTATION)
     ┌──────────────────────┐
     │ LoggerSubject        │----> Multiple Observers
     │ + register(observer) │       (Metrics, Alert)
     │ + notify(event)      │
     └──────────────────────┘


Must-Say Design Talking Points (Super Short)
✅ Design Patterns Used


Singleton → Logger (one instance globally)


Strategy Pattern → LogFormatter, RotationPolicy, Filter algorithms


Chain of Responsibility → Filters process log records sequentially


Observer Pattern → Notify on log rotation, errors


Decorator → Add additional handlers/filters dynamically



✅ Thread Safety


LogRecord is immutable


Synchronized handlers for concurrent writes


BlockingQueue for async logging


Atomic reference for log level changes



✅ OOD Principles


SRP → Each handler/filter has single responsibility


OCP → Add new handler/filter without modifying Logger


LSP → All handlers extend LogHandler correctly


ISP → Separate interfaces: LogHandler, LogFilter, LogFormatter


DIP → Logger depends on abstractions



✅ Extensibility


Add new handler (DatabaseHandler) → extend LogHandler


Add new filter (IPFilter) → implement LogFilter


Add new formatter (XMLFormatter) → implement LogFormatter


Add async logging → use ExecutorService


Add log aggregation → new AggregationHandler



🏁 One-Sentence System Flow
Log call → Logger checks level → applies Filters → formats with Formatter → routes to Handlers → Handlers write to destinations → Observers notified on events.

If you want, I can also give you a clean class diagram UML image or a 2-min verbal pitch for the interviewer.



