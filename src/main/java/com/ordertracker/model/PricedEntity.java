package com.ordertracker.model;

// Week 1: Abstraction through an abstract base class.
public abstract class PricedEntity {

    private final String currency;

    protected PricedEntity() {
        this("USD");
    }

    protected PricedEntity(String currency) {
        this.currency = (currency == null || currency.isBlank()) ? "USD" : currency;
    }

    public String getCurrency() {
        return currency;
    }

    public abstract double getSubtotal();

    public double getTax(double taxRatePercent) {
        return getSubtotal() * (taxRatePercent / 100.0);
    }

    public double getTotalWithTax(double taxRatePercent) {
        return getSubtotal() + getTax(taxRatePercent);
    }
}
