# Expense Sharing Platform – Architecture Overview

## 1. Purpose
- Build a Splitwise-style system that records shared expenses, tracks balances between members, and supports real-time collaboration.
- Support individuals or groups, multiple split strategies, and strong auditing without blocking future expansion (mobile apps, multi-currency, premium features).

## 2. Guiding Principles
- **Consistency first**: monetary updates run inside transactions with optimistic concurrency checks to avoid race conditions in balances.
- **Stateless services**: horizontal scaling is simple; session data lives in tokens or caches.
- **Event-driven extensions**: observers broadcast balance updates, notifications, and analytics without slowing the main write path.
- **Pattern-aligned**: use Factory, Strategy, Observer, Decorator, and Singleton to keep the codebase modular, testable, and easy to evolve.

## 3. High-Level Architecture
- **Clients**: Web/mobile apps calling JSON/GraphQL APIs; WebSocket channel for live updates.
- **API Gateway**: Handles request auth, throttling, and routes into core services.
- **Expense Service** *(core domain)*:
  - Validates users/groups, creates expenses via `ExpenseFactory`.
  - Delegates split math to `SplitStrategy` implementations.
  - Persists expenses, splits, and ledger adjustments atomically.
  - Publishes domain events (`ExpenseCreated`, `BalanceAdjusted`).
- **Balance Service**:
  - Maintains per-user ledgers, supports simplified and detailed views (who owes whom).
  - Offers settlement operations (paybacks, reminders).
- **Notification Service**:
  - Subscribes to observer events, triggers push/email/WebSocket notifications.
- **Reporting/Analytics**:
  - Consumes events asynchronously for budgets, history, and exports.
- **Shared Infrastructure**:
  - **Relational DB** (e.g., PostgreSQL) with tables for `users`, `groups`, `expenses`, `splits`, `balances`, `settlements`, `events`.
  - **Message bus** (Kafka/PubSub) for event propagation.
  - **Cache** (Redis) for hot balances, group membership, rate limits.

## 4. Domain Model Snapshot
- `User`: profile, preferred currency, notification preferences.
- `Group`: members, expense policies, default split strategy.
- `Expense`: metadata (payer, total amount, currency, tags, attachments), references chosen `SplitStrategy`.
- `Split`: result rows (participant, amount owed/owedTo).
- `Balance`: aggregated ledger entries between pairs of participants.
- `Settlement`: recorded payments that reduce balances.
- `AuditTrail`: immutable log of expense lifecycle events.

## 5. Data Flow (Expense Creation)
1. Client submits expense payload with chosen split mode.
2. API authenticates user; rate limits to defend against abuse.
3. Service loads group snapshot (members, currency), verifies payer permissions.
4. `ExpenseFactory` builds concrete expense object; validation rules live inside the factory.
5. Expense invokes its `SplitStrategy` to compute splits (equal, exact, ratio, shares).
6. In a DB transaction:
   - Insert expense header and split rows.
   - Adjust pairwise balances (using upsert with `version` column to support optimistic locking).
   - Emit domain events.
7. Commit transaction; publish events to bus.
8. Observers consume events and fan out notifications, analytics, and caches.

## 6. Concurrency & Consistency
- **Optimistic concurrency**: ledger tables include `version`; updates use `WHERE version = ?` to prevent lost updates. On failure, service reloads state and retries strategy calculation.
- **Idempotent operations**: expense creation and settlement APIs accept client-generated `requestId` to avoid duplicates on retries.
- **Worker safety**: long-running tasks (settlement reminders, monthly reports) acquire distributed locks keyed by group to prevent duplicate executions.
- **Thread-safe singletons**: global services (`EventBus`, `ConfigRegistry`) designed with immutable configuration and concurrent collections.
- **Observer isolation**: event handlers run asynchronously; failures do not roll back the primary transaction. Poison queues capture repeated failures for manual review.

## 7. Pattern Usage Mapping
- **Factory**: `ExpenseFactory` chooses between `EqualExpense`, `ExactExpense`, `PercentageExpense`, etc. Hides construction, enforces invariants, simplifies testing.
- **Strategy**: `SplitStrategy` interface; concrete strategies compute owed amounts. Keeps math composable and thread-safe.
- **Observer**: `EventBus` (singleton) lets `BalanceObserver`, `NotificationObserver`, and `AnalyticsObserver` subscribe to domain events without tight coupling.
- **Decorator**: `AuditedExpenseDecorator`, `CurrencyConversionDecorator`, `DiscountedExpenseDecorator` wrap base expenses to add cross-cutting behaviour (logging, conversion, promotions).
- **Singleton**: `ConfigurationRegistry`, `EventBus`, `ExchangeRateProvider` (read-mostly, immutable state) to avoid redundant heavy initialisation.

## 8. Module Breakdown
- `api`: controllers, DTO mapping, validation.
- `domain`: entities, value objects, factories, strategies, decorators, observers.
- `application`: services orchestrating repository calls, transactions, event publishing.
- `infrastructure`: database repositories, message publisher/subscriber, cache adapters, external gateway integrations.
- `support`: configuration, security, background processing, monitoring.

## 9. Extensibility Hooks
- **New split modes**: implement `SplitStrategy`, register in factory.
- **Premium features**: add decorators (e.g., `ExpenseInsuranceDecorator`) without altering existing code paths.
- **Multi-currency**: plug in `ExchangeRateProvider` singleton and apply decorator during factory creation.
- **Real-time UI**: observers feed WebSocket gateway; clients subscribe to group channels for instant updates.
- **Integrations**: event stream consumed by external accounting tools or payment gateways.

## 10. Operational Considerations
- **Testing pyramid**: unit tests for strategies/decorators; contract tests for API; integration tests using containers for DB and bus; load tests to validate concurrency assumptions.
- **Monitoring**: metrics on expense creation latency, observer lag, retry counts; distributed tracing to connect API request to observer notifications.
- **Security**: JWT/OAuth for user auth, row-level security on DB tables (per group membership), audit logging for compliance, role-based access for group admins vs members.
- **Disaster recovery**: periodic logical backups of DB, event replay for rebuilding projections, chaos drills for message bus outages.

---

This document should be read together with `DESIGN_PATTERNS.md` and the commented Java skeleton in `src/` for hands-on understanding.


