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
 * Divides the total amount based on a "share count" per participant.
 * Metadata key "share_weights" -> List<Map<String,Object>>
 * Example entry: { "participantId": "u123", "shares": 2 }
 */
@SuppressWarnings("unchecked")
public final class ShareCountSplitStrategy implements SplitStrategy {

    @Override
    public List<Split> calculateSplits(Expense expense) {
        ExpenseMetadata metadata = expense.metadata();
        Object raw = metadata.asMap().get("share_weights");
        if (!(raw instanceof List<?> rawList)) {
            throw new IllegalStateException("share_weights metadata must be provided for share-count split");
        }

        int totalShares = 0;
        for (Object entryObj : rawList) {
            Map<?, ?> entry = (Map<?, ?>) entryObj;
            totalShares += Integer.parseInt(entry.get("shares").toString());
        }

        if (totalShares <= 0) {
            throw new IllegalStateException("share-count split requires total shares > 0");
        }

        BigDecimal total = expense.amount();
        List<Split> splits = new ArrayList<>();
        BigDecimal allocated = BigDecimal.ZERO;

        for (Object entryObj : rawList) {
            Map<?, ?> entry = (Map<?, ?>) entryObj;
            String participantId = entry.get("participantId").toString();
            int shares = Integer.parseInt(entry.get("shares").toString());

            BigDecimal share = total
                    .multiply(BigDecimal.valueOf(shares))
                    .divide(BigDecimal.valueOf(totalShares), 2, RoundingMode.HALF_UP);

            splits.add(new Split(participantId, share));
            allocated = allocated.add(share);
        }

        if (!splits.isEmpty()) {
            BigDecimal correction = total.subtract(allocated);
            Split last = splits.get(splits.size() - 1);
            splits.set(splits.size() - 1, new Split(last.participantId(), last.amountOwed().add(correction)));
        }

        return splits;
    }
}











