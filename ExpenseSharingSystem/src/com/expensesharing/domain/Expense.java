package com.expensesharing.domain;

import com.expensesharing.patterns.strategy.SplitStrategy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Base class for all expenses. Concrete subclasses may enforce additional
 * invariants but most business logic funnels through this abstraction.
 *
 * Keeping the base class small helps with testability: unit tests can inherit
 * or use composition to verify behaviour.
 */
public abstract class Expense {

    protected final String id;
    protected final String groupId;
    protected final String payerId;
    protected final BigDecimal amount;
    protected final String currency;
    protected final String description;
    protected final Instant expenseDate;
    protected final SplitStrategy splitStrategy;
    protected final List<String> participantIds;
    protected final ExpenseMetadata metadata;

    protected Expense(
            String id,
            String groupId,
            String payerId,
            BigDecimal amount,
            String currency,
            String description,
            Instant expenseDate,
            SplitStrategy splitStrategy,
            List<String> participantIds,
            ExpenseMetadata metadata
    ) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.groupId = Objects.requireNonNull(groupId, "groupId must not be null");
        this.payerId = Objects.requireNonNull(payerId, "payerId must not be null");
        this.amount = Objects.requireNonNull(amount, "amount must not be null");
        this.currency = Objects.requireNonNull(currency, "currency must not be null");
        this.description = Objects.requireNonNull(description, "description must not be null");
        this.expenseDate = Objects.requireNonNull(expenseDate, "expenseDate must not be null");
        this.splitStrategy = Objects.requireNonNull(splitStrategy, "splitStrategy must not be null");
        this.participantIds = List.copyOf(Objects.requireNonNull(participantIds, "participantIds must not be null"));
        this.metadata = Objects.requireNonNull(metadata, "metadata must not be null");
    }

    public String id() {
        return id;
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

    public Instant expenseDate() {
        return expenseDate;
    }

    /**
     * Delegates to the configured strategy to compute per-participant splits.
     */
    public List<Split> calculateSplits() {
        return splitStrategy.calculateSplits(this);
    }

    /**
     * Hooks for each concrete expense to enforce additional validation.
     */
    public abstract void 
    validate();

    public List<String> participantIds() {
        return participantIds;
    }

    public ExpenseMetadata metadata() {
        return metadata;
    }
}

