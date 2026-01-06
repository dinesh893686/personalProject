

Amazon Locker System – LLD (Single Diagram with Explanations)
                           ┌──────────────────────────────┐
                           │        Customer               │
                           ├──────────────────────────────┤
                           │ customerId                    │
                           │ name, phone                   │
                           └───────────┬──────────────────┘
                                       │ Picks package using OTP
                                       ▼
 ┌──────────────────────────────┐     ┌────────────────────────────┐
 │         Package              │     │      OTP / Passcode        │
 ├──────────────────────────────┤     ├────────────────────────────┤
 │ packageId                    │     │ otpCode (hashed)           │
 │ sizeType (S/M/L)             │     │ expiryTimestamp            │
 │ status (IN_TRANSIT/AT_LOCKER)│     │ packageId                  │
 │ customerId                   │     └────────────────────────────┘
 │ assignedLockerId             │            │ Generates & Validates
 └──────────┬───────────────────┘            ▼
            │ Assigned To             ┌──────────────────────────────┐
            ▼                         │  LockerManagementService     │
 ┌──────────────────────────────┐     ├──────────────────────────────┤
 │           Locker             │     │ assignLocker(pkg)            │
 ├──────────────────────────────┤     │ generateOTP(pkg)             │
 │ lockerId                     │     │ validateOTP(otp)             │
 │ sizeType                     │     │ releaseLocker(lockerId)      │
 │ status (AVAILABLE, RESERVED) │     │ updatePackageStatus()        │
 │ hubId                        │     └──────────────┬──────────────┘
 │ currentPackageId             │                    │
 │ doorState (OPEN/CLOSED)      │                    │ Sends unlock /
 └──────────────┬───────────────┘                    │ receives events
                │                                     ▼
                │ Belongs to                ┌───────────────────────────────┐
                ▼                            │     LockerHubService (IoT)    │
 ┌──────────────────────────────┐            ├───────────────────────────────┤
 │        LockerHub             │            │ maintainMQTTConnection()       │
 ├──────────────────────────────┤            │ processDoorEvents()            │
 │ hubId                        │            │ sendUnlockCommand()            │
 │ location                     │            │ trackHeartbeat(locker)         │
 │ lockers: List<Locker>        │            └──────────────┬────────────────┘
 └──────────────────────────────┘                           │
                                                            │ MQTT/WebSockets
                                                            ▼
                                            ┌─────────────────────────────────┐
                                            │     Physical Locker Device      │
                                            ├─────────────────────────────────┤
                                            │ microcontroller                 │
                                            │ sensors (door, occupancy)       │
                                            │ network module (4G/WiFi)        │
                                            │ receives unlock command          │
                                            │ sends heartbeat + events         │
                                            └─────────────────────────────────┘


                ┌───────────────────────────────┐      ┌──────────────────────────────┐
                │       Redis Cache              │      │        DynamoDB (DB)         │
                ├───────────────────────────────┤      ├──────────────────────────────┤
                │ OTP Store (TTL)               │      │ Package table (source truth) │
                │ Locker Availability Cache     │      │ Locker table                 │
                │ Package Lookup Cache          │      │ Hub table                    │
                └───────────────────────────────┘      └──────────────────────────────┘

🔍 Short descriptions of each entity (interview friendly)
1. Customer

Represents the user who will pick up the package from locker using OTP.

2. Package

Stores package details, size, status, and assigned locker.

3. OTP / Passcode

Short-lived, hashed passcode used by customer to open locker.

4. Locker

Represents a single compartment in a hub. Tracks:

availability

size

door state

associated package

5. LockerHub

A physical location containing multiple lockers (like a cluster).

6. LockerManagementService (LMS)

Core service:

assigns lockers

generates OTP

validates OTP

updates package state

7. LockerHubService (IoT)

Manages communication with physical locker devices using MQTT/WebSockets:

unlock commands

heartbeats

sensor events

8. Physical Locker Device

Real hardware with sensors & a microcontroller.

9. Redis Cache

Stores HOT data:

OTP (TTL)

locker availability

fast package lookups

10. DynamoDB

Source of truth for:

packages

lockers

hubs

🧠 How to explain this diagram in the interview (30 seconds)

“This is my LLD of Amazon Locker. We have core entities like Package, Locker, OTP and LockerHub. LMS handles locker assignment, OTP creation and validation. LockerHubService maintains persistent MQTT/WebSocket connections with lockers for real-time unlock and sensor events. Redis stores hot data such as locker availability and OTPs, while DynamoDB acts as the durable source of truth. The physical locker device sends heartbeats and receives unlock commands. The whole flow ensures real-time, secure, and scalable locker operations.”

If you want, I can also give you a sequence diagram or HLD diagram based on this.

Yes — covering design patterns is a big plus in System Design interviews, especially at Amazon.
You don’t need to list 10 patterns — just 3–4 relevant patterns used in your locker system design.
Below is the perfect answer with exact patterns, where used, and how to explain them.

⭐ Design Patterns Used in Amazon Locker System (Interview-Ready Explanation)
Here are 5 patterns that naturally fit the Amazon Locker architecture.
Use these EXACT LINES in the interview — they are crisp and strong.

✅ 1. Singleton Pattern
Where used:


Redis connection manager


MQTT client connection manager


DynamoDB client


Logger instance


Interview sentence:

“Services like Redis connection pools, MQTT broker clients, and DynamoDB clients are implemented as singletons to avoid creating multiple heavy connections and to ensure efficient resource usage.”


✅ 2. Factory Pattern
Where used:


Creating different types of lockers (Small/Medium/Large)


Creating OTP generators (numeric OTP, QR code OTP, etc.)


Creating different notification channels (Email/SMS/Push)


Interview sentence:

“The system uses a Factory pattern to create objects like locker types or OTP generators based on configuration, making the system extensible without touching existing code.”


✅ 3. Observer Pattern (Pub/Sub)
Where used:


Locker device → LockerHubService (door open, heartbeat)


Package events → Notification service


Locker health → Monitoring dashboards


Redis Pub/Sub for locker state changes


Interview sentence:

“The locker IoT device notifies the backend about door events, heartbeats, and sensor updates. This is naturally modeled using an Observer / Pub-Sub pattern, enabling real-time asynchronous communication.”


✅ 4. Strategy Pattern
Where used:


Locker assignment algorithm:


Best-Fit


First-Fit


Random-Fit for fallback




OTP generation strategy:


6-digit numerical


Alphanumeric


HMAC-based secured OTP




Interview sentence:

“Locker assignment uses the Strategy pattern — the system can switch between best-fit, first-fit, or fallback assignment strategies without changing the client code.”


✅ 5. Repository Pattern
Where used:


LMS reads/writes from:


DynamoDB (Package table)


DynamoDB (Locker table)


Redis cache




LockerHubService reads/writes locker state


Interview sentence:

“The Repository pattern abstracts DynamoDB and Redis access from the business logic, making LMS and LockerHubService more testable and clean.”


⭐ (Optional Bonus) 6. Command Pattern
Where used:


UnlockCommand


UpdateLockerStatusCommand


RetryUnlockCommand


SyncStateCommand


Interview sentence:

“Unlock actions to the physical locker are modeled as Commands, which can be queued, retried, and replayed if the device comes back online. This cleanly handles IoT reliability issues.”


⭐ (Optional Bonus) 7. Circuit Breaker Pattern
Where used:


If locker is offline or MQTT broker unstable


LMS stops sending commands temporarily


Fail fast to avoid waiting on slow hardware


Interview sentence:

“A circuit breaker protects the system from repeatedly sending commands to an offline locker by failing fast and auto-recovering when the device comes back.”


🎯 What YOU should say in interview (perfect 30-second answer)

“The system uses several well-known patterns.
At the infrastructure level, we use Singleton for Redis/DynamoDB/MQTT clients.
Locker assignment and OTP generation apply the Strategy pattern to support different algorithms.
Locker devices communicating through MQTT follow an Observer (Pub/Sub) pattern for real-time events.
Data interactions are abstracted using the Repository pattern for clean separation.
Unlock actions to lockers use the Command pattern, enabling retries and replay for offline devices.
These patterns together make the system modular, scalable, and easy to extend.”


If you want, I can now add:
🔥 Where these patterns appear in your LLD diagram
🔥 Which OOP principles (SOLID) this design follows
🔥 Exact words to describe patterns in HLD round
Just tell me!