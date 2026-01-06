package com.expensesharing.singleton;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Singleton that caches currency exchange rates. Implementation keeps things
 * intentionally simple but shows thread-safe read/write patterns.
 */
public final class ExchangeRateProvider {

    private static volatile ExchangeRateProvider instance;

    private final Map<String, BigDecimal> rateByCurrency = new ConcurrentHashMap<>();
    private final String baseCurrency;

    private ExchangeRateProvider(String baseCurrency) {
        this.baseCurrency = Objects.requireNonNull(baseCurrency, "baseCurrency");
        // Seed with neutral rate.
        rateByCurrency.put(baseCurrency, BigDecimal.ONE);
    }

    public static ExchangeRateProvider getInstance(String baseCurrency) {
        ExchangeRateProvider local = instance;
        if (local == null) {
            synchronized (ExchangeRateProvider.class) {
                local = instance;
                if (local == null) {
                    instance = local = new ExchangeRateProvider(baseCurrency);
                }
            }
        }
        return local;
    }

    public String getBaseCurrency() {
        return baseCurrency;
    }

    public void updateRate(String currency, BigDecimal rate) {
        rateByCurrency.put(currency, rate);
    }

    public BigDecimal lookupRate(String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) {
            return BigDecimal.ONE;
        }
        BigDecimal fromRate = rateByCurrency.getOrDefault(fromCurrency, BigDecimal.ONE);
        BigDecimal toRate = rateByCurrency.getOrDefault(toCurrency, BigDecimal.ONE);
        // Convert via base currency.
        return fromRate.divide(toRate, 4, java.math.RoundingMode.HALF_UP);
    }
}

