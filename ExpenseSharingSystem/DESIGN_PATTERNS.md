# Design Patterns in the Expense Sharing Platform

The code skeleton in `src/` demonstrates how each requested pattern fits into a Splitwise-style system. This note breaks down the intent, roles, and collaboration points. All example class names refer to the commented Java code provided.

## Factory – `ExpenseFactory`
- **Intent**: Centralise creation of expense variants and enforce invariants (currency support, default decorators).
- **Collaborators**: Receives raw `ExpenseDraft` DTO; returns concrete `Expense` (`EqualExpense`, `ExactExpense`, `PercentageExpense`, `ShareExpense`).
- **Benefits**:
  - Callers stay ignorant of constructor details.
  - Easy to plug in decorators (e.g., audit logging) inside factory.
  - Test doubles can swap in alternative factory implementations.

## Strategy – `SplitStrategy`
- **Intent**: Encapsulate different share-computation rules in interchangeable objects.
- **Collaborators**: `Expense` delegates to its `SplitStrategy` to build `List<Split>`; strategies receive immutable inputs to stay thread-safe.
- **Implementations**:
  - `EqualSplitStrategy`
  - `ExactSplitStrategy`
  - `PercentageSplitStrategy`
  - `ShareCountSplitStrategy`
- **Concurrency Note**: Strategies keep no shared mutable state, so multiple threads can reuse instances safely.

## Observer – `EventBus` & Observers
- **Intent**: Publish domain events without coupling the core expense workflow to secondary concerns.
- **Key Types**:
  - `DomainEvent` hierarchy (`ExpenseCreatedEvent`, `BalanceAdjustedEvent`).
  - `EventBus` (singleton) managing thread-safe subscription and asynchronous dispatch.
  - Observers: `NotificationObserver`, `BalanceProjectionObserver`, `AnalyticsObserver`.
- **Benefits**:
  - Write path remains fast; observers run on separate executors.
  - New subscribers (e.g., WebSocket push) join without changing core logic.

## Decorator – `ExpenseDecorator`
- **Intent**: Layer optional behaviour around an expense (auditing, multi-currency conversion).
- **Implementations**:
  - `AuditedExpenseDecorator`
  - `CurrencyAdjustingExpenseDecorator`
- **Usage**: Factory wraps base expense before returning to application layer.
- **Concurrency Note**: Decorators delegate to thread-safe collaborators (e.g., `ExchangeRateProvider`) to stay safe under load.

## Singleton – `EventBus`, `ConfigurationRegistry`, `ExchangeRateProvider`
- **Intent**: Provide a single shared instance for read-mostly services.
- **Implementation Details**:
  - `EventBus` uses double-checked locking and concurrent collections.
  - `ConfigurationRegistry` loads immutable settings at startup.
  - `ExchangeRateProvider` caches rates with atomic updates.
- **Testability**: Exposed through interfaces so tests can inject fakes.

---

**Learning Path**  
1. Read `ARCHITECTURE.md` for system context.  
2. Inspect the commented Java classes to see patterns in action.  
3. Experiment by adding new strategies or observers to solidify understanding.  
4. Use the TODO comments in code as prompts for exercises.  


