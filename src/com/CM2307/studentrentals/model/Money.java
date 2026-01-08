package com.CM2307.studentrentals.model;


import java.util.Objects;

/**
 * Value object for money.
 * Stores amount in pennies to avoid floating-point issues.
 */
public final class Money {
    private final int amountInPennies;

    public Money(int amountInPennies) {
        if (amountInPennies <= 0) {
            throw new IllegalArgumentException("amountInPennies must be > 0");
        }
        this.amountInPennies = amountInPennies;
    }

    public static Money gbpFromPounds(int pounds) {
        if (pounds <= 0) throw new IllegalArgumentException("pounds must be > 0");
        return new Money(pounds * 100);
    }

    public int getAmountInPennies() {
        return amountInPennies;
    }

    public int toWholePoundsFloor() {
        return amountInPennies / 100;
    }

    @Override
    public String toString() {
        // simple formatting for CLI
        int pounds = amountInPennies / 100;
        int pennies = Math.abs(amountInPennies % 100);
        return "£" + pounds + "." + (pennies < 10 ? "0" : "") + pennies;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Money other)) return false;
        return this.amountInPennies == other.amountInPennies;
    }

    @Override
    public int hashCode() {
        return Objects.hash(amountInPennies);
    }
}

