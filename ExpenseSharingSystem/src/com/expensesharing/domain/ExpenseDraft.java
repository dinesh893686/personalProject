package com.expensesharing.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable DTO used by the application layer to hand validated user intent
 * into the domain layer. Think of it as the "form" the client submits after
 * basic request validation ran in controllers.
 *
 * A factory or builder usually creates this object so we can be sure all fields
 * are present before the domain logic kicks in.
 */
public final class ExpenseDraft {

/**
     * Identifies the group inside which this expense will live.
     */
private final String groupId;
    /**
     * User who paid upfront; the factory uses this to enforce permissions.
     */
    private final String payerId;
    /**
     * Total amount as submitted by the requester.
     */
    private final BigDecimal amount;
    /**
     * ISO currency code. Helpful when we later add multi-currency support.
     */
    private final String currency;
    /**
     * A human readable description (e.g., "Dinner at FoodPlace").
     */
    private final String description;
    /**
     * The split mode selected by the client (equal, exact, percentage, etc.).
     */
    private final String splitStrategyKey;
    /**
     * Participant IDs involved in the expense. Order does not matter; strategies decide.
     */
    private final List<String> participantIds;
    /**
     * Optional map that carries strategy-specific knobs. Examples: precise amounts,
     * ratios, discount flags.
     */
    private final Map<String, Object> strategyPayload;
    /**
     * Client side idempotency key that lets the service detect retries.
     */
    private final String requestId;
    /**
     * Timestamp when client recorded the expense; useful for offline mode.
     */
    private final Instant expenseDate;

    public ExpenseDraft(
            String groupId,
            String payerId,
            BigDecimal amount,
            String currency,
            String description,
            String splitStrategyKey,
            List<String> participantIds,
            Map<String, Object> strategyPayload,
            String requestId,
            Instant expenseDate
    ) {
        this.groupId = Objects.requireNonNull(groupId, "groupId must be provided");
        this.payerId = Objects.requireNonNull(payerId, "payerId must be provided");
        this.amount = Objects.requireNonNull(amount, "amount must be provided");
        this.currency = Objects.requireNonNull(currency, "currency must be provided");
        this.description = Objects.requireNonNull(description, "description must be provided");
        this.splitStrategyKey = Objects.requireNonNull(splitStrategyKey, "splitStrategyKey must be provided");
        this.participantIds = List.copyOf(Objects.requireNonNull(participantIds, "participantIds must be provided"));
        this.strategyPayload = Map.copyOf(Objects.requireNonNull(strategyPayload, "strategyPayload must be provided"));
        this.requestId = Objects.requireNonNull(requestId, "requestId must be provided");
        this.expenseDate = Objects.requireNonNull(expenseDate, "expenseDate must be provided");
    }

    public String groupId() {
        return groupId;
    }

    public String payerId() {
        return payerId;
    }

    public BigDecimal amount() {
        return amount;
    }

    public String currency() {
        return currency;
    }

    public String description() {
        return description;
    }

    public String splitStrategyKey() {
        return splitStrategyKey;
    }

    public List<String> participantIds() {
        return participantIds;
    }

    public Map<String, Object> strategyPayload() {
        return strategyPayload;
    }

    public String requestId() {
        return requestId;
    }

    public Instant expenseDate() {
        return expenseDate;
    }
}


