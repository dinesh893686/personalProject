package com.expensesharing.patterns.observer;

/**
 * Observers implement this interface and subscribe to the EventBus.
 */
public interface DomainEventObserver {
    void onEvent(DomainEvent event);
}











