package com.expensesharing.patterns.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Thread-safe singleton event bus. Uses CopyOnWriteArrayList for subscriber registry
 * because event registration happens rarely while reads (publish) happen frequently.
 */
public final class EventBus {

    private static final EventBus INSTANCE = new EventBus();

    private final List<DomainEventObserver> observers = new CopyOnWriteArrayList<>();
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

    private EventBus() {
    }

    public static EventBus getInstance() {
        return INSTANCE;
    }

    public void register(DomainEventObserver observer) {
        observers.add(observer);
    }

    public void unregister(DomainEventObserver observer) {
        observers.remove(observer);
    }

    public void publish(DomainEvent event) {
        for (DomainEventObserver observer : observers) {
            executor.submit(() -> observer.onEvent(event));
        }
    }
}


