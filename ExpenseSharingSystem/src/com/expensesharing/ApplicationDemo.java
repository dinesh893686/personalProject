package com.expensesharing;

import com.expensesharing.application.ExpenseService;
import com.expensesharing.domain.Expense;
import com.expensesharing.domain.ExpenseDraft;
import com.expensesharing.infrastructure.InMemoryBalanceRepository;
import com.expensesharing.infrastructure.InMemoryExpenseRepository;
import com.expensesharing.patterns.factory.ExpenseFactory;
import com.expensesharing.patterns.observer.AnalyticsObserver;
import com.expensesharing.patterns.observer.BalanceProjectionObserver;
import com.expensesharing.patterns.observer.EventBus;
import com.expensesharing.patterns.observer.NotificationObserver;
import com.expensesharing.singleton.ExchangeRateProvider;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Tiny bootstrap class showing how the pieces fit together. This is not meant to
 * be production-ready code—rather, it doubles as a live tutorial.
 */
public final class ApplicationDemo {

    public static void main(String[] args) {
        // --- Infrastructure setup ----------------------------------------------------------
        EventBus eventBus = EventBus.getInstance();
        eventBus.register(new NotificationObserver());
        eventBus.register(new BalanceProjectionObserver());
        eventBus.register(new AnalyticsObserver());

        ExchangeRateProvider exchangeRateProvider = ExchangeRateProvider.getInstance("USD");
        exchangeRateProvider.updateRate("INR", new BigDecimal("0.012"));

        ExpenseFactory factory = new ExpenseFactory(exchangeRateProvider);
        InMemoryExpenseRepository expenseRepository = new InMemoryExpenseRepository();
        InMemoryBalanceRepository balanceRepository = new InMemoryBalanceRepository();

        ExpenseService expenseService = new ExpenseService(factory, expenseRepository, balanceRepository, eventBus);

        // --- Use case: equal split ---------------------------------------------------------
        ExpenseDraft dinnerDraft = new ExpenseDraft(
                "grp-123",                // groupId
                "user-alice",             // payerId
                new BigDecimal("120.00"), // amount
                "USD",                    // currency
                "Team dinner",            // description
                "equal",                  // strategy key
                List.of("user-alice", "user-bob", "user-cara"), // participants
                Map.of(),                 // strategy payload not needed for equal split
                "request-001",            // idempotency key
                Instant.now()             // expense date
        );

        Expense dinnerExpense = expenseService.recordExpense(dinnerDraft);
        System.out.println("Recorded dinner expense: " + dinnerExpense.id());

        // --- Use case: percentage split with currency conversion ---------------------------
        ExpenseDraft homeDraft = new ExpenseDraft(
                "grp-123",
                "user-dinesh",
                new BigDecimal("10000.00"),
                "INR",
                "Home utility bill",
                "percentage",
                List.of("user-dinesh", "user-eli", "user-fran"),
                Map.of(
                        "percentage_shares", List.of(
                                Map.of("participantId", "user-dinesh", "percentage", 50),
                                Map.of("participantId", "user-eli", "percentage", 30),
                                Map.of("participantId", "user-fran", "percentage", 20)
                        )
                ),
                "request-002",
                Instant.now()
        );

        Expense homeExpense = expenseService.recordExpense(homeDraft);
        System.out.println("Recorded home expense: " + homeExpense.id());

        // Balances are adjusted in USD because of the decorator.
        System.out.println("Ledger entry (dinesh->eli): " +
                balanceRepository.balanceBetween("user-dinesh", "user-eli"));
    }
}


