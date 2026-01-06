package com.expensesharing.infrastructure;

import com.expensesharing.domain.Split;
import com.expensesharing.patterns.observer.BalanceAdjustedEvent;
import com.expensesharing.patterns.observer.EventBus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps a simple map of balances keyed by (creditor, debtor). Uses optimistic update style:
 * fetch current value, add amount, put back. ConcurrentHashMap handles thread safety for us.
 */
public final class InMemoryBalanceRepository implements BalanceRepository {

    private final Map<String, BigDecimal> balances = new ConcurrentHashMap<>();
    private final EventBus eventBus = EventBus.getInstance();

    @Override
    public void applySplits(String groupId, String payerId, List<Split> splits) {
        for (Split split : splits) {
            if (split.participantId().equals(payerId)) {
                continue; // Payer doesn't owe themselves.
            }
            String key = key(payerId, split.participantId());
            balances.merge(key, split.amountOwed(), BigDecimal::add);

            eventBus.publish(new BalanceAdjustedEvent(payerId, split.participantId(), split.amountOwed()));
        }
    }

    public BigDecimal balanceBetween(String creditorId, String debtorId) {
        return balances.getOrDefault(key(creditorId, debtorId), BigDecimal.ZERO);
    }

    private static String key(String creditorId, String debtorId) {
        return creditorId + "->" + debtorId;
    }
}











