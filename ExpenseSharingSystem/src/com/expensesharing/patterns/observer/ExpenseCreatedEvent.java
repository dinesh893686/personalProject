package com.expensesharing.patterns.observer;

import java.time.Instant;
import java.util.List;

/**
 * Fired after an expense is successfully persisted. Observers use it to update
 * projections, notify users, or kick off analytics.
 */
public final class ExpenseCreatedEvent implements DomainEvent {

    private final String expenseId;
    private final String groupId;
    private final String payerId;
    private final List<String> participantIds;
    private final Instant occurredAt;

    public ExpenseCreatedEvent(String expenseId, String groupId, String payerId, List<String> participantIds) {
        this.expenseId = expenseId;
        this.groupId = groupId;
        this.payerId = payerId;
        this.participantIds = List.copyOf(participantIds);
        this.occurredAt = Instant.now();
    }

    @Override
    public String getName() {
        return "ExpenseCreated";
    }

    @Override
    public Instant occurredAt() {
        return occurredAt;
    }

    public String expenseId() {
        return expenseId;
    }

    public String groupId() {
        return groupId;
    }

    public String payerId() {
        return payerId;
    }

    public List<String> participantIds() {
        return participantIds;
    }
}











