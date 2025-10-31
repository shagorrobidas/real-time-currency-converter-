package com.currencyconverter.service;

import com.currencyconverter.model.ExchangeRate;
import com.currencyconverter.model.RateCache;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;

public class ExchangeRateService {
    private static final String API_KEY = "32202fe96197bc98e8516579"; // Get free at https://app.exchangerate-api.com
    private static final String API_URL = "https://v6.exchangerate-api.com/v6/" + API_KEY + "/latest/";

    private final HttpClient client = HttpClient.newHttpClient();

    public ExchangeRate fetchRates(String baseCurrency) {
        ExchangeRate cached = RateCache.load();
        if (cached != null && cached.getBase().equals(baseCurrency)) {
            System.out.println("Using cached rates for " + baseCurrency);
            return cached;
        }

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL + baseCurrency))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                JsonObject ratesObj = json.getAsJsonObject("conversion_rates");

                Map<String, Double> rates = new HashMap<>();
                for (String key : ratesObj.keySet()) {
                    rates.put(key, ratesObj.get(key).getAsDouble());
                }

                ExchangeRate rate = new ExchangeRate(rates, baseCurrency);
                RateCache.save(rate);
                return rate;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return cached;
    }
}
