package com.expensesharing.patterns.strategy;

import com.expensesharing.domain.Expense;
import com.expensesharing.domain.ExpenseMetadata;
import com.expensesharing.domain.Split;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Applies percentage weights stored in metadata key "percentage_shares".
 * Each entry contains a participantId and percentage (0-100).
 */
@SuppressWarnings("unchecked")
public final class PercentageSplitStrategy implements SplitStrategy {

    @Override
    public List<Split> calculateSplits(Expense expense) {
        ExpenseMetadata metadata = expense.metadata();
        Object raw = metadata.asMap().get("percentage_shares");
        if (!(raw instanceof List<?> rawList)) {
            throw new IllegalStateException("percentage_shares metadata must be provided for percentage split");
        }

        BigDecimal total = expense.amount();
        List<Split> splits = new ArrayList<>();
        BigDecimal allocated = BigDecimal.ZERO;

        for (Object entryObj : rawList) {
            if (!(entryObj instanceof Map<?, ?> entry)) {
                throw new IllegalStateException("each percentage_shares entry must be a map");
            }
            String participantId = entry.get("participantId").toString();
            BigDecimal percentage = new BigDecimal(entry.get("percentage").toString());
            BigDecimal share = total.multiply(percentage).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            splits.add(new Split(participantId, share));
            allocated = allocated.add(share);
        }

        // Adjust last participant to absorb rounding so we guarantee the sum equals the total.
        if (!splits.isEmpty()) {
            BigDecimal correction = total.subtract(allocated);
            Split last = splits.get(splits.size() - 1);
            splits.set(splits.size() - 1, new Split(last.participantId(), last.amountOwed().add(correction)));
        }

        return splits;
    }
}











