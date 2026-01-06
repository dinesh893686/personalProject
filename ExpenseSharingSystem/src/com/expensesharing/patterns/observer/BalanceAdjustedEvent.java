package com.expensesharing.patterns.observer;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Emitted when the ledger changes for a pair of participants. Helps downstream
 * services keep materialized views in sync.
 */
public final class BalanceAdjustedEvent implements DomainEvent {

    private final String creditorId;
    private final String debtorId;
    private final BigDecimal amount;
    private final Instant occurredAt;

    public BalanceAdjustedEvent(String creditorId, String debtorId, BigDecimal amount) {
        this.creditorId = creditorId;
        this.debtorId = debtorId;
        this.amount = amount;
        this.occurredAt = Instant.now();
    }

    @Override
    public String getName() {
        return "BalanceAdjusted";
    }

    @Override
    public Instant occurredAt() {
        return occurredAt;
    }

    public String creditorId() {
        return creditorId;
    }

    public String debtorId() {
        return debtorId;
    }

    public BigDecimal amount() {
        return amount;
    }
}











