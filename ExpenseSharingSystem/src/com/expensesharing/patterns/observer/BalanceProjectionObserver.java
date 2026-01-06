package com.expensesharing.patterns.observer;

/**
 * Updates read models (denormalised tables/caches) whenever balances change.
 */
public final class BalanceProjectionObserver implements DomainEventObserver {

    @Override
    public void onEvent(DomainEvent event) {
        if ("BalanceAdjusted".equals(event.getName())) {
            // In production: balanceProjectionRepository.applyChange(...)
        }
    }
}











