package com.expensesharing.infrastructure;

import com.expensesharing.domain.Split;

import java.util.List;

/**
 * Handles ledger updates. In a full implementation this would run inside a database transaction.
 */
public interface BalanceRepository {

    void applySplits(String groupId, String payerId, List<Split> splits);
}


