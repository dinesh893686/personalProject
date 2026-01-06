                   ┌────────────────────────────┐
                   │    BookingSystem (Singleton)
                   │  - theaters: List<Theater>
                   │  - bookingStrategy (Strategy)
                   │  - paymentProcessor (Strategy)
                   │  - notificationService
                   │-----------------------------------------
                   │  + getInstance()
                   │  + searchShows(criteria)
                   │  + bookSeats(showId, seats, user)
                   │  + cancelBooking(bookingId)
                   └────────────────────────────┘
                                   │
                                   │ has multiple
                                   ▼
      ┌───────────────────────────────────────────┐
      │            Theater                        │
      │ - theaterId, name, location               │
      │ - screens: List<Screen> (Composition)     │
      │-------------------------------------------│
      │ + getScreens()                             │
      │ + addScreen(screen)                        │
      └───────────────────────────────────────────┘
                                   │
                                   │ contains
                                   ▼
     ┌─────────────────────────────────────────────────────┐
     │              Screen                                │
     │ - screenId, name                                    │
     │ - seats: Map<SeatId, Seat> (Composition)           │
     │ - shows: List<Show>                                 │
     │-----------------------------------------------------│
     │ + getAvailableSeats(showId)                         │
     │ + bookSeats(showId, seatIds)                        │
     └─────────────────────────────────────────────────────┘
                                   │
                                   │ contains
                                   ▼
     ┌─────────────────────────────────────────────────────┐
     │              Seat                                  │
     │ - seatId, row, column                               │
     │ - seatType (enum)                                   │
     │ - isReserved (volatile)                            │
     │-----------------------------------------------------│
     │ + reserve()  (thread-safe, synchronized)           │
     │ + release()                                         │
     └─────────────────────────────────────────────────────┘


         Show (abstract) ───────────────┐
     ┌───────────────────────┐             │ Factory Pattern
     │ - showId, movie       │◄────────────┘
     │ - startTime, endTime  │
     │ + getPrice()          │
     └───────────────────────┘
           ▲         ▲         ▲
   RegularShow  PremiumShow  IMAXShow
   extends      extends       extends
   Show         Show          Show


                 SeatAllocationStrategy (Strategy)
        ┌────────────────────────────────────────────┐
        │ + allocateSeats(show, numSeats, preference) │
        └────────────────────────────────────────────┘
           ▲                           ▲
           │                           │
     AdjacentSeatStrategy    RandomSeatStrategy
     (default)               (open for extension)


                  PaymentProcessor (Strategy)
        ┌────────────────────────────────────────────┐
        │ + processPayment(booking, method)          │
        │ + refund(bookingId)                        │
        └────────────────────────────────────────────┘
           ▲             ▲                ▲
           │             │                │
   CreditCardPayment  UPIpayment  WalletPayment


                  ┌────────────────────────────────┐
                  │      Booking                    │
                  │ - bookingId                     │
                  │ - user                          │
                  │ - show                          │
                  │ - seats: List<Seat>              │
                  │ - totalAmount                   │
                  │ - status                        │
                  │ - bookingTime                   │
                  │--------------------------------│
                  │ immutable object               │
                  └────────────────────────────────┘


     Observer Pattern (for events like BOOKING_CONFIRMED)
     ┌──────────────────────┐
     │ BookingSubject      │----> Multiple Observers
     │ + register(observer) │       (EmailService, SMSService)
     │ + notify(event)      │
     └──────────────────────┘


Must-Say Design Talking Points (Super Short)
✅ Design Patterns Used


Singleton → BookingSystem (one instance globally)


Factory Pattern → ShowFactory creates different show types


Strategy Pattern → Seat allocation, Payment processing


Observer Pattern → Notify users on booking confirmation


Decorator → Add-ons (snacks, premium seats)



✅ Thread Safety


Seat reservation uses synchronized/atomic operations


Booking uses optimistic locking


ConcurrentHashMap for show-seat mapping


BlockingQueue for booking requests



✅ OOD Principles


SRP → Each class has single responsibility


OCP → Add new show type or payment method without modifying existing code


LSP → All shows extend Show correctly


ISP → Separate interfaces: PaymentProcessor, SeatAllocationStrategy


DIP → BookingSystem depends on abstractions



✅ Extensibility


Add new show type (3DShow) → extend Show + update Factory


Add new payment method → new PaymentProcessor


Add new seat allocation logic → new Strategy


Add waitlist feature → new WaitlistManager


Add loyalty points → Decorator pattern



🏁 One-Sentence System Flow
User searches shows → selects show and seats → SeatAllocationStrategy allocates → creates Booking → PaymentProcessor processes payment → seats reserved → Observer notifies user → booking confirmed.

If you want, I can also give you a clean class diagram UML image or a 2-min verbal pitch for the interviewer.



