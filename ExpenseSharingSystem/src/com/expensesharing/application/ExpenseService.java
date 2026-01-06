package com.expensesharing.application;

import com.expensesharing.domain.Expense;
import com.expensesharing.domain.ExpenseDraft;
import com.expensesharing.domain.Split;
import com.expensesharing.infrastructure.BalanceRepository;
import com.expensesharing.infrastructure.ExpenseRepository;
import com.expensesharing.patterns.factory.ExpenseFactory;
import com.expensesharing.patterns.observer.EventBus;
import com.expensesharing.patterns.observer.ExpenseCreatedEvent;

import java.util.List;

/**
 * Application service orchestrates the use cases. It coordinates repositories, factories,
 * and event publication while keeping domain objects clean.
 */
public final class ExpenseService {

    private final ExpenseFactory expenseFactory;
    private final ExpenseRepository expenseRepository;
    private final BalanceRepository balanceRepository;
    private final EventBus eventBus;

    public ExpenseService(
            ExpenseFactory expenseFactory,
            ExpenseRepository expenseRepository,
            BalanceRepository balanceRepository,
            EventBus eventBus
    ) {
        this.expenseFactory = expenseFactory;
        this.expenseRepository = expenseRepository;
        this.balanceRepository = balanceRepository;
        this.eventBus = eventBus;
    }

    /**
     * Primary use case: record an expense and update balances. In a real system this method
     * would run in a transaction boundary managed by the application framework.
     */
    public Expense recordExpense(ExpenseDraft draft) {
        Expense expense = expenseFactory.createExpense(draft);
        List<Split> splits = expense.calculateSplits();

        // Persist the expense and splits atomically.
        expenseRepository.save(expense, splits);

        // Update balances. Infrastructure layer ensures thread safety / transactions.
        balanceRepository.applySplits(expense.groupId(), expense.payerId(), splits);

        // Notify observers asynchronously.
        eventBus.publish(new ExpenseCreatedEvent(expense.id(), expense.groupId(), expense.payerId(), expense.participantIds()));

        return expense;
    }
}


