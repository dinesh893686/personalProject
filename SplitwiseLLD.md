                   ┌────────────────────────────┐
                   │    ExpenseManager (Singleton)
                   │  - users: Map<UserId, User>
                   │  - expenses: List<Expense>
                   │  - splitStrategy (Strategy)
                   │  - currencyConverter (Adapter)
                   │-----------------------------------------
                   │  + getInstance()
                   │  + addExpense(expense)
                   │  + settleBalance(userId1, userId2)
                   │  + getBalanceSheet(userId)
                   └────────────────────────────┘
                                   │
                                   │ manages
                                   ▼
      ┌───────────────────────────────────────────┐
      │            User                            │
      │ - userId, name, email                       │
      │ - balances: Map<UserId, Balance>           │
      │-------------------------------------------│
      │ + addBalance(owedTo, amount)               │
      │ + getTotalOwed()                           │
      │ + getTotalOwedTo()                         │
      └───────────────────────────────────────────┘
                                   │
                                   │ contains
                                   ▼
     ┌─────────────────────────────────────────────────────┐
     │              Balance                                │
     │ - owedTo: UserId                                     │
     │ - amount: Money (immutable)                         │
     │ - currency                                           │
     │-----------------------------------------------------│
     │ + add(amount)  (thread-safe)                        │
     │ + subtract(amount)                                 │
     └─────────────────────────────────────────────────────┘


         Expense (abstract) ───────────────┐
     ┌───────────────────────┐             │ Factory Pattern
     │ - expenseId           │◄────────────┘
     │ - paidBy: User         │
     │ - amount: Money        │
     │ + split()              │
     └───────────────────────┘
           ▲         ▲         ▲
   EqualExpense  ExactExpense  PercentExpense
   extends       extends       extends
   Expense       Expense       Expense


                 SplitStrategy (Strategy)
        ┌────────────────────────────────────────────┐
        │ + split(expense, participants)           │
        └────────────────────────────────────────────┘
           ▲                           ▲
           │                           │
     EqualSplitStrategy      ExactSplitStrategy
     (default)               (open for extension)


                  CurrencyConverter (Adapter)
        ┌────────────────────────────────────────────┐
        │ + convert(amount, fromCurrency, toCurrency)│
        └────────────────────────────────────────────┘
           ▲                           ▲
           │                           │
     ExchangeRateAPI      CryptoCurrencyAPI
     (external service)    (external service)


                  ┌────────────────────────────────┐
                  │      Money                     │
                  │ - amount (BigDecimal)           │
                  │ - currency (enum)               │
                  │--------------------------------│
                  │ immutable object               │
                  │ + add(), subtract(), multiply() │
                  └────────────────────────────────┘


                  ┌────────────────────────────────┐
                  │      ExpenseShare              │
                  │ - user                          │
                  │ - amount: Money                 │
                  │ - shareType                     │
                  │--------------------------------│
                  │ immutable object               │
                  └────────────────────────────────┘


     Observer Pattern (for events like EXPENSE_ADDED)
     ┌──────────────────────┐
     │ ExpenseSubject      │----> Multiple Observers
     │ + register(observer) │       (NotificationService, Analytics)
     │ + notify(event)      │
     └──────────────────────┘


Must-Say Design Talking Points (Super Short)
✅ Design Patterns Used


Singleton → ExpenseManager (one instance globally)


Factory Pattern → ExpenseFactory creates different expense types


Strategy Pattern → Split calculation algorithms


Adapter Pattern → Currency conversion with external APIs


Observer Pattern → Notify users on expense updates


Command Pattern → Expense operations (undoable)



✅ Thread Safety


Balance updates use AtomicReference for Money


ConcurrentHashMap for user balances


Synchronized expense addition


Immutable Money and ExpenseShare objects



✅ OOD Principles


SRP → Each class has single responsibility


OCP → Add new expense type or split strategy without modifying existing code


LSP → All expenses extend Expense correctly


ISP → Separate interfaces: SplitStrategy, CurrencyConverter


DIP → ExpenseManager depends on abstractions



✅ Extensibility


Add new expense type (LoanExpense) → extend Expense + update Factory


Add new split strategy (RatioSplit) → new SplitStrategy


Add new currency → extend Currency enum


Add group expenses → new GroupManager


Add bill splitting → new BillSplitter



🏁 One-Sentence System Flow
User creates expense → ExpenseFactory creates expense type → SplitStrategy calculates shares → updates User balances → CurrencyConverter converts if needed → Observer notifies participants → balance sheet updated.

If you want, I can also give you a clean class diagram UML image or a 2-min verbal pitch for the interviewer.



