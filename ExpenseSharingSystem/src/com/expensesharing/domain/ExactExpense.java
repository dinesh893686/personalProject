package com.expensesharing.domain;

import com.expensesharing.patterns.strategy.SplitStrategy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Expense variant where the requester supplies exact amounts per participant.
 * Validation ensures the sum of provided amounts matches the total.
 */
public final class ExactExpense extends Expense {

    public ExactExpense(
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
        Number sum = metadata.getNumber("exact_total");
        if (sum == null) {
            throw new IllegalStateException("Exact expense metadata must include 'exact_total'");
        }
        if (new BigDecimal(sum.toString()).compareTo(amount) != 0) {
            throw new IllegalStateException("Exact splits must sum to the expense total");
        }
    }
}


