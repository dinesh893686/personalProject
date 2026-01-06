package com.expensesharing.domain;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Value object representing a single participant's share for an expense.
 * Value objects should be immutable and implement equals/hashCode if we
 * ever plan on putting them in collections or comparing in tests.
 */
public final class Split {

    private final String participantId;
    private final BigDecimal amountOwed;

    public Split(String participantId, BigDecimal amountOwed) {
        this.participantId = Objects.requireNonNull(participantId, "participantId required");
        this.amountOwed = Objects.requireNonNull(amountOwed, "amountOwed required");
    }

    public String participantId() {
        return participantId;
    }

    public BigDecimal amountOwed() {
        return amountOwed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Split split = (Split) o;
        return participantId.equals(split.participantId) && amountOwed.equals(split.amountOwed);
    }

    @Override
    public int hashCode() {
        return Objects.hash(participantId, amountOwed);
    }

    @Override
    public String toString() {
        return "Split{" +
                "participantId='" + participantId + '\'' +
                ", amountOwed=" + amountOwed +
                '}';
    }
}











