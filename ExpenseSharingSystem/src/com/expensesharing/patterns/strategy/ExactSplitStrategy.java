package com.expensesharing.patterns.strategy;

import com.expensesharing.domain.Expense;
import com.expensesharing.domain.ExpenseMetadata;
import com.expensesharing.domain.Split;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Uses caller-provided exact amounts per participant. The metadata map
 * is expected to contain an entry "exact_amounts" -> List<Map<String,Object>>
 * with keys "participantId" and "amount".
 *
 * Note: In a production system we would model this data with dedicated types
 * rather than raw maps, but for the learning skeleton we keep it simple.
 */
@SuppressWarnings("unchecked")
public final class ExactSplitStrategy implements SplitStrategy {

    @Override
    public List<Split> calculateSplits(Expense expense) {
        ExpenseMetadata metadata = expense.metadata();
        Object raw = metadata.asMap().get("exact_amounts");
        if (!(raw instanceof List<?> rawList)) {
            throw new IllegalStateException("exact_amounts metadata must be provided for exact split");
        }

        List<Split> splits = new ArrayList<>();
        for (Object entryObj : rawList) {
            if (!(entryObj instanceof Map<?, ?> entry)) {
                throw new IllegalStateException("each exact_amounts entry must be a map");
            }
            String participantId = entry.get("participantId").toString();
            BigDecimal amount = new BigDecimal(entry.get("amount").toString());
            splits.add(new Split(participantId, amount));
        }

        return splits;
    }
}











