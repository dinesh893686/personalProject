package com.expensesharing.domain;

import com.expensesharing.patterns.strategy.SplitStrategy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Expense variant where each participant contributes a number of "shares" or units.
 * For instance, in a rental scenario one roommate may hold 2 shares while others hold 1.
 */
public final class ShareCountExpense extends Expense {

    public ShareCountExpense(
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
        Number shares = metadata.getNumber("total_shares");
        if (shares == null || shares.intValue() <= 0) {
            throw new IllegalStateException("Share-based expense requires 'total_shares' > 0");
        }
    }
}











