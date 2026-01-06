                   ┌────────────────────────────┐
                   │        ParkingLot (Singleton)
                   │  - levels: List<Level>
                   │  - entryGates, exitGates
                   │  - spotAllocationStrategy (Strategy)
                   │-----------------------------------------
                   │  + getInstance()
                   │  + findSpot(vehicle)
                   │  + park(vehicle)
                   │  + unpark(ticketId)
                   └────────────────────────────┘
                                   │
                                   │ has multiple
                                   ▼
      ┌───────────────────────────────────────────┐
      │                  Level                    │
      │ - floorNo                                   │
      │ - spots: List<ParkingSpot> (Composition)    │
      │------------------------------------------- │
      │ + getAvailableSpot(vehicleType)             │
      └───────────────────────────────────────────┘
                                   │
                                   │ contains
                                   ▼
     ┌─────────────────────────────────────────────────────┐
     │                    ParkingSpot                      │
     │ - id, type (enum), isFree (volatile)                │
     │-----------------------------------------------------│
     │ + occupy()  (thread-safe, synchronized/blocking)    │
     │ + free()                                             │
     └─────────────────────────────────────────────────────┘


         Vehicle (abstract) ───────────────┐
     ┌───────────────────────┐             │ Factory Pattern
     │ - license, type        │◄────────────┘
     │ + getType()            │
     └───────────────────────┘
           ▲         ▲         ▲
   Car extends   Bike extends   Truck extends
   Vehicle       Vehicle         Vehicle


                 SpotAllocationStrategy (Strategy)
        ┌────────────────────────────────────────────┐
        │ + findSpot(levels, vehicle)                │
        └────────────────────────────────────────────┘
           ▲                           ▲
           │                           │
     NearestSpotStrategy       CheapestSpotStrategy
     (default, configurable)   (open for extension)


                  ┌────────────────────────────────┐
                  │         Ticket                 │
                  │ - ticketId                     │
                  │ - vehicle                      │
                  │ - entryTime                    │
                  │ - spot                         │
                  │--------------------------------│
                  │ immutable object               │
                  └────────────────────────────────┘


                  PaymentProcessor (Strategy)
        ┌────────────────────────────────────────────┐
        │ + calculateAmount(ticket)                  │
        │ + pay(amount, method)                      │
        └────────────────────────────────────────────┘
           ▲             ▲                ▲
           │             │                │
   HourlyPayment   DailyPayment      EventBasedPayment


     Observer Pattern (for events like FULL/AVAILABLE)
     ┌──────────────────────┐
     │ ParkingLotSubject    │----> Multiple Observers
     │ + register(observer) │       (DisplayBoard, MobileApp)
     │ + notify(event)      │
     └──────────────────────┘

Must-Say Design Talking Points (Super Short)
✅ Design Patterns Used


Singleton → ParkingLot (only one instance globally)


Factory Pattern → VehicleFactory creates Car/Bike/Truck


Strategy Pattern → Spot allocation, Payment calculation


Observer Pattern → Notify display boards when level full


Decorator (optional) → Add-ons to payment (tax, coupons)



✅ Thread Safety


ParkingSpot has synchronized/atomic occupy() & free()


Ticket object is immutable


Spot allocation uses ConcurrentHashMap or locks



✅ OOD Principles


SRP → Each class has single responsibility


OCP → Add new vehicle type or payment type without modifying existing code (plug new Strategy)


LSP → Car/Bike/Truck extend Vehicle correctly


ISP → Separate interfaces: AllocationStrategy, PaymentStrategy


DIP → ParkingLot depends on abstractions (Strategy interfaces)



✅ Extensibility


Add EVChargingSpot → extend ParkingSpot


Add new payment (UPI, Subscription) → new PaymentStrategy


Add new spot assignment logic → new Strategy



🏁 One-Sentence System Flow
Vehicle enters → Strategy allocates spot → create Ticket → occupy spot → exit → PaymentStrategy calculates bill → free spot → observers notified.

If you want, I can also give you a clean class diagram UML image or a 2-min verbal pitch for the interviewer.