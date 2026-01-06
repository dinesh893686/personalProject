package com.expensesharing.patterns.strategy;

import com.expensesharing.domain.Expense;
import com.expensesharing.domain.Split;

import java.util.List;

/**
 * Strategy interface captures how we calculate individual shares for an expense.
 * Each implementation must be stateless (or at least thread-safe) so we can reuse
 * instances safely in multiple threads.
 */
public interface SplitStrategy {

    /**
     * Computes a list of splits for the given expense. Implementations should rely only
     * on the data provided by the expense and its related payload.
     */
    List<Split> calculateSplits(Expense expense);
}


