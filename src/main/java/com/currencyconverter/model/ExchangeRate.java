package com.currencyconverter.model;

import java.time.LocalDateTime;
import java.util.Map;

public class ExchangeRate {
    private Map<String, Double> rates;
    private LocalDateTime lastUpdated;
    private String base;

    public ExchangeRate(Map<String, Double> rates, String base) {
        this.rates = rates;
        this.base = base;
        this.lastUpdated = LocalDateTime.now();
    }

    public double convert(double amount, String from, String to) {
        if (from.equals(base) && rates.containsKey(to)) {
            return amount * rates.get(to);
        }
        return 0;
    }

    public Map<String, Double> getRates() { return rates; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public String getBase() { return base; }
}
