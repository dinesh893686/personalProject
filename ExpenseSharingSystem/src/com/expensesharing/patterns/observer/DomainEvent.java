package com.expensesharing.patterns.observer;

import java.time.Instant;

/**
 * Marker interface for domain events. Keeping it small makes it easy to evolve.
 */
public interface DomainEvent {
    String getName();

    Instant occurredAt();
}











