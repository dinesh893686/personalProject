package com.expensesharing.patterns.decorator;

import com.expensesharing.domain.Expense;

import java.time.Instant;

/**
 * Adds audit logging around validation. In a real system this would push records
 * into an audit store; here we simply simulate with comments and optional hooks.
 */
public final class AuditedExpenseDecorator extends ExpenseDecorator {

    public AuditedExpenseDecorator(Expense delegate) {
        super(delegate);
    }

    @Override
    public void validate() {
        Instant start = Instant.now();
        try {
            super.validate();
            // In production: auditLogRepository.recordSuccess(...)
        } catch (RuntimeException ex) {
            // In production: auditLogRepository.recordFailure(...)
            throw ex;
        } finally {
            // In production: metricsRegistry.timer("expense.validation").record(Duration.between(start, Instant.now()));
        }
    }
}


