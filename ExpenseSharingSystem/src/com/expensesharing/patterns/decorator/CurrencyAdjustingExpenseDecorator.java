package com.expensesharing.patterns.decorator;

import com.expensesharing.domain.Expense;
import com.expensesharing.domain.Split;
import com.expensesharing.singleton.ExchangeRateProvider;

import java.math.BigDecimal;
import java.util.List;

/**
 * Performs a simple currency conversion so downstream ledger updates can operate on a base currency.
 * The underlying expense still exposes the original currency for display purposes.
 */
public final class CurrencyAdjustingExpenseDecorator extends ExpenseDecorator {

    private final ExchangeRateProvider exchangeRateProvider;

    public CurrencyAdjustingExpenseDecorator(Expense delegate, ExchangeRateProvider exchangeRateProvider) {
        super(delegate);
        this.exchangeRateProvider = exchangeRateProvider;
    }

    @Override
    public List<Split> calculateSplits() {
        List<Split> originalSplits = super.calculateSplits();
        BigDecimal rate = exchangeRateProvider.lookupRate(delegate.currency(), exchangeRateProvider.getBaseCurrency());

        return originalSplits.stream()
                .map(split -> new Split(split.participantId(), split.amountOwed().multiply(rate)))
                .toList();
    }
}











