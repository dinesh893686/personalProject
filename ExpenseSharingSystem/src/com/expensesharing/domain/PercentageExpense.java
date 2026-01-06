package com.expensesharing.domain;

import com.expensesharing.patterns.strategy.SplitStrategy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Percentage-based expenses allow callers to specify how much each participant
 * owes as a percentage of the total amount.
 */
public final class PercentageExpense extends Expense {

    public PercentageExpense(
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
        Number totalPercentage = metadata.getNumber("percentage_total");
        if (totalPercentage == null) {
            throw new IllegalStateException("Percentage expense metadata must include 'percentage_total'");
        }
        if (Math.abs(totalPercentage.doubleValue() - 100.0) > 0.01) {
            throw new IllegalStateException("Percentage splits must add up to 100%");
        }
    }
}











