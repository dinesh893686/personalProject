package com.expensesharing.infrastructure;

import com.expensesharing.domain.Expense;
import com.expensesharing.domain.Split;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Toy in-memory persistence used in the demo. Thread-safe structures make it safe
 * for concurrent access during tests.
 */
public final class InMemoryExpenseRepository implements ExpenseRepository {

    private final ConcurrentMap<String, ExpenseRecord> store = new ConcurrentHashMap<>();

    @Override
    public void save(Expense expense, List<Split> splits) {
        store.put(expense.id(), new ExpenseRecord(expense, List.copyOf(splits)));
    }

    public ExpenseRecord find(String expenseId) {
        return store.get(expenseId);
    }

    public List<ExpenseRecord> findAll() {
        return new ArrayList<>(store.values());
    }

    /**
     * Simple record type bundling expense and its splits.
     */
    public record ExpenseRecord(Expense expense, List<Split> splits) {
    }
}


