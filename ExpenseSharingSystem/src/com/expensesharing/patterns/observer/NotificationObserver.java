package com.expensesharing.patterns.observer;

/**
 * Pretend observer that would integrate with email/push gateways. Here we just
 * note where such integration would live.
 */
public final class NotificationObserver implements DomainEventObserver {

    @Override
    public void onEvent(DomainEvent event) {
        if ("ExpenseCreated".equals(event.getName())) {
            // In production: notificationService.notifyParticipants(...)
        }
    }
}











