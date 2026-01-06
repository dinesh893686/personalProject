package com.expensesharing.patterns.strategy;

import com.expensesharing.domain.Expense;
import com.expensesharing.domain.Split;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Divides the expense equally across participants. Monetary math always uses BigDecimal
 * with explicit rounding rules to avoid surprises from binary floating-point.
 */
public final class EqualSplitStrategy implements SplitStrategy {

    @Override
    public List<Split> calculateSplits(Expense expense) {
        int participants = expense.participantIds().size();
        if (participants == 0) {
            throw new IllegalStateException("Equal split requires participants");
        }

        BigDecimal total = expense.amount();
        BigDecimal baseShare = total.divide(BigDecimal.valueOf(participants), 2, RoundingMode.DOWN);

        List<Split> splits = new ArrayList<>(participants);
        BigDecimal allocated = BigDecimal.ZERO;

        // Distribute base share to everyone first.
        for (String participantId : expense.participantIds()) {
            splits.add(new Split(participantId, baseShare));
            allocated = allocated.add(baseShare);
        }

        // Any remainder (because of rounding) stays to be assigned starting from the payer
        // to maintain deterministic behaviour.
        BigDecimal remainder = total.subtract(allocated);
        int index = 0;
        while (remainder.compareTo(BigDecimal.ZERO) > 0 && index < splits.size()) {
            Split current = splits.get(index);
            BigDecimal adjustedShare = current.amountOwed().add(new BigDecimal("0.01"));
            splits.set(index, new Split(current.participantId(), adjustedShare));
            remainder = remainder.subtract(new BigDecimal("0.01"));
            index++;
        }

        return splits;
    }
}


