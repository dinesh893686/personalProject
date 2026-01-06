                   ┌────────────────────────────┐
                   │    VendingMachine (Singleton)
                   │  - inventory: Inventory
                   │  - paymentProcessor (Strategy)
                   │  - state: MachineState (State Pattern)
                   │  - dispenser: ProductDispenser
                   │-----------------------------------------
                   │  + getInstance()
                   │  + selectProduct(productId)
                   │  + insertPayment(amount, method)
                   │  + dispenseProduct()
                   │  + cancelTransaction()
                   └────────────────────────────┘
                                   │
                                   │ manages
                                   ▼
      ┌───────────────────────────────────────────┐
      │            Inventory                      │
      │ - products: Map<ProductId, ProductSlot>   │
      │ - refillStrategy (Strategy)                │
      │-------------------------------------------│
      │ + getProduct(productId)                    │
      │ + updateQuantity(productId, delta)         │
      │ + refill(productId, quantity)              │
      └───────────────────────────────────────────┘
                                   │
                                   │ contains
                                   ▼
     ┌─────────────────────────────────────────────────────┐
     │              ProductSlot                           │
     │ - productId, quantity, maxCapacity                  │
     │ - price                                              │
     │-----------------------------------------------------│
     │ + decrement()  (thread-safe, atomic)                │
     │ + increment()                                        │
     │ + isAvailable()                                     │
     └─────────────────────────────────────────────────────┘


         Product (abstract) ───────────────┐
     ┌───────────────────────┐             │ Factory Pattern
     │ - id, name, price      │◄────────────┘
     │ + getPrice()           │
     └───────────────────────┘
           ▲         ▲         ▲
   SnackProduct  BeverageProduct  CandyProduct
   extends       extends          extends
   Product       Product          Product


                 PaymentProcessor (Strategy)
        ┌────────────────────────────────────────────┐
        │ + processPayment(amount, method)          │
        │ + refund(transactionId)                    │
        └────────────────────────────────────────────┘
           ▲                           ▲
           │                           │
     CashProcessor         CardProcessor
     (default)             (open for extension)


                  MachineState (State Pattern)
        ┌────────────────────────────────────────────┐
        │ + selectProduct()                          │
        │ + insertPayment()                           │
        │ + dispense()                                │
        │ + cancel()                                  │
        └────────────────────────────────────────────┘
           ▲             ▲                ▲
           │             │                │
   IdleState    PaymentState    DispensingState


                  ┌────────────────────────────────┐
                  │      Transaction               │
                  │ - transactionId                 │
                  │ - productId                     │
                  │ - amount                        │
                  │ - paymentMethod                 │
                  │ - status                        │
                  │ - timestamp                      │
                  │--------------------------------│
                  │ immutable object               │
                  └────────────────────────────────┘


     Observer Pattern (for events like PRODUCT_OUT_OF_STOCK)
     ┌──────────────────────┐
     │ MachineSubject       │----> Multiple Observers
     │ + register(observer) │       (InventoryManager, Alert)
     │ + notify(event)      │
     └──────────────────────┘


Must-Say Design Talking Points (Super Short)
✅ Design Patterns Used


Singleton → VendingMachine (one instance per machine)


State Pattern → IdleState, PaymentState, DispensingState


Strategy Pattern → Payment processing, Refill strategy


Factory Pattern → Product creation


Observer Pattern → Notify on low stock, errors


Command Pattern → Transaction operations (undoable)



✅ Thread Safety


ProductSlot uses AtomicInteger for quantity


Synchronized state transitions


ConcurrentHashMap for inventory


Atomic reference for machine state



✅ OOD Principles


SRP → Each class has single responsibility


OCP → Add new product type or payment method without modifying existing code


LSP → All products extend Product correctly


ISP → Separate interfaces: PaymentProcessor, RefillStrategy


DIP → VendingMachine depends on abstractions



✅ Extensibility


Add new product type → extend Product + update Factory


Add new payment method (MobilePay) → new PaymentProcessor


Add new state (MaintenanceState) → new State implementation


Add refill scheduling → new RefillStrategy


Add discount system → Decorator pattern



🏁 One-Sentence System Flow
User selects product → State changes to Payment → User inserts payment → PaymentProcessor processes → State changes to Dispensing → ProductDispenser dispenses → State returns to Idle → Observers notified.

If you want, I can also give you a clean class diagram UML image or a 2-min verbal pitch for the interviewer.



