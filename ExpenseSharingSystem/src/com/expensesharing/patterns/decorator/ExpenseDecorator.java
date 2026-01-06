package com.expensesharing.patterns.decorator;

import com.expensesharing.domain.Expense;
import com.expensesharing.domain.ExpenseMetadata;
import com.expensesharing.domain.Split;
import com.expensesharing.patterns.strategy.SplitStrategy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Base decorator that forwards all calls to the wrapped expense. Subclasses can
 * override specific methods to add behaviour before or after delegating.
 */
public abstract class ExpenseDecorator extends Expense {

    protected final Expense delegate;

    protected ExpenseDecorator(Expense delegate) {
        // We mirror the delegate's immutable state into this decorator so getters stay consistent.
        super(
                delegate.id(),
                delegate.groupId(),
                delegate.payerId(),
                delegate.amount(),
                delegate.currency(),
                delegate.description(),
                delegate.expenseDate(),
                extractStrategy(delegate),
                delegate.participantIds(),
                delegate.metadata()
        );
        this.delegate = delegate;
    }

    private static SplitStrategy extractStrategy(Expense delegate) {
        // Delegating split calculations keeps 1:1 behaviour unless a concrete decorator overrides it.
        return expense -> delegate.calculateSplits();
    }

    @Override
    public void validate() {
        delegate.validate();
    }

    @Override
    public List<Split> calculateSplits() {
        return delegate.calculateSplits();
    }

    @Override
    public BigDecimal amount() {
        return delegate.amount();
    }

    @Override
    public String currency() {
        return delegate.currency();
    }

    @Override
    public Instant expenseDate() {
        return delegate.expenseDate();
    }

    @Override
    public ExpenseMetadata metadata() {
        return delegate.metadata();
    }
}











