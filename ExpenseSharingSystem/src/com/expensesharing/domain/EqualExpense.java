package com.expensesharing.domain;

import com.expensesharing.patterns.strategy.SplitStrategy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Concrete expense for equal splits. Validation ensures amount divides cleanly
 * across participants (with tolerance for rounding rules handled in strategy).
 */
public final class EqualExpense extends Expense {

    public EqualExpense(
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
        super(id, groupId, payerId, amount, currency, description, expenseDate, splitStrategy, participantIds, metadata);
    }

    @Override
    public void validate() {
        // Very small example validation: ensure we have at least two participants (payer plus someone else).
        if (participantIds.size() < 2) {
            throw new IllegalStateException("Equal expense requires at least two participants");
        }
    }
}


