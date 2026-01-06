package com.expensesharing.patterns.factory;

import com.expensesharing.domain.EqualExpense;
import com.expensesharing.domain.ExactExpense;
import com.expensesharing.domain.Expense;
import com.expensesharing.domain.ExpenseDraft;
import com.expensesharing.domain.ExpenseMetadata;
import com.expensesharing.domain.PercentageExpense;
import com.expensesharing.domain.ShareCountExpense;
import com.expensesharing.patterns.decorator.AuditedExpenseDecorator;
import com.expensesharing.patterns.decorator.CurrencyAdjustingExpenseDecorator;
import com.expensesharing.patterns.strategy.EqualSplitStrategy;
import com.expensesharing.patterns.strategy.ExactSplitStrategy;
import com.expensesharing.patterns.strategy.PercentageSplitStrategy;
import com.expensesharing.patterns.strategy.ShareCountSplitStrategy;
import com.expensesharing.singleton.ExchangeRateProvider;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Factory constructs the appropriate expense subtype and decorates it with cross-cutting behaviour.
 * The goal is to pull construction logic out of the application service so unit tests can supply
 * a fake factory and we can add new expense types with minimal changes.
 */
public final class ExpenseFactory {

    /**
     * Registry linking strategy keys to simple builders. Maps keep it flexible and easy to extend.
     */
    private final Map<String, ExpenseBuilder> registry = new HashMap<>();

    /**
     * External collaborator that handles currency conversion. Implemented as a singleton but injected
     * into the factory so we can swap in test doubles if required.
     */
    private final ExchangeRateProvider exchangeRateProvider;

    public ExpenseFactory(ExchangeRateProvider exchangeRateProvider) {
        this.exchangeRateProvider = exchangeRateProvider;
        registerDefaults();
    }

    private void registerDefaults() {
        registry.put("equal", draft -> new EqualExpense(
                randomId(),
                draft.groupId(),
                draft.payerId(),
                draft.amount(),
                draft.currency(),
                draft.description(),
                draft.expenseDate(),
                new EqualSplitStrategy(),
                draft.participantIds(),
                new ExpenseMetadata(draft.strategyPayload())
        ));

        registry.put("exact", draft -> new ExactExpense(
                randomId(),
                draft.groupId(),
                draft.payerId(),
                draft.amount(),
                draft.currency(),
                draft.description(),
                draft.expenseDate(),
                new ExactSplitStrategy(),
                draft.participantIds(),
                new ExpenseMetadata(draft.strategyPayload())
        ));

        registry.put("percentage", draft -> new PercentageExpense(
                randomId(),
                draft.groupId(),
                draft.payerId(),
                draft.amount(),
                draft.currency(),
                draft.description(),
                draft.expenseDate(),
                new PercentageSplitStrategy(),
                draft.participantIds(),
                new ExpenseMetadata(draft.strategyPayload())
        ));

        registry.put("shares", draft -> new ShareCountExpense(
                randomId(),
                draft.groupId(),
                draft.payerId(),
                draft.amount(),
                draft.currency(),
                draft.description(),
                draft.expenseDate(),
                new ShareCountSplitStrategy(),
                draft.participantIds(),
                new ExpenseMetadata(draft.strategyPayload())
        ));
    }

    /**
     * Main entry point. Selects a builder based on the key, constructs the expense, applies decorators,
     * then returns the final object.
     */
    public Expense createExpense(ExpenseDraft draft) {
       ExpenseBuilder builder = registry.get(draft.splitStrategyKey());
        if (builder == null) {
            throw new IllegalArgumentException("Unsupported split strategy: " + draft.splitStrategyKey());
        }

        Expense rawExpense = builder.build(draft);
        rawExpense.validate();

        // Wrap with decorators to add audit trail and currency handling.
        return decorate(rawExpense);
    }

    /**
     * Allows callers to register additional expense types at runtime. Useful for feature flags
     * or premium additions.
     */
    public void register(String key, ExpenseBuilder builder) {
        registry.put(key, builder);
    }

    private Expense decorate(Expense rawExpense) {
        Expense decorated = new AuditedExpenseDecorator(rawExpense);
        if (!"USD".equals(rawExpense.currency())) {
            decorated = new CurrencyAdjustingExpenseDecorator(decorated, exchangeRateProvider);
        }
        return decorated;
    }

    private static String randomId() {
        return UUID.randomUUID().toString();
    }

    /**
     * Functional interface so each registry entry can be written as a lambda.
     */
    @FunctionalInterface
    public interface ExpenseBuilder {
        Expense build(ExpenseDraft draft);
    }
}


