package com.expensesharing.patterns.observer;

/**
 * Ships events to downstream analytics pipelines. In real life this could push
 * to a Kafka topic dedicated to data warehousing.
 */
public final class AnalyticsObserver implements DomainEventObserver {

    @Override
    public void onEvent(DomainEvent event) {
        // In production: analyticsProducer.publish(event)
    }
}











