package com.expensesharing.infrastructure;

import com.expensesharing.domain.Expense;
import com.expensesharing.domain.Split;

import java.util.List;

/**
 * Repository abstraction that hides the persistence technology (SQL, NoSQL, etc.).
 */
public interface ExpenseRepository {

    void save(Expense expense, List<Split> splits);
}











