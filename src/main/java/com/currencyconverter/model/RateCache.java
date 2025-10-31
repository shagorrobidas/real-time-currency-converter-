package com.currencyconverter.model;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class RateCache {
    private static final String CACHE_FILE = "cache_rates.json";
    private static final Gson gson = new Gson();

    public static void save(ExchangeRate rate) {
        Map<String, Object> data = new HashMap<>();
        data.put("base", rate.getBase());
        data.put("rates", rate.getRates());
        data.put("timestamp", rate.getLastUpdated().toString());

        try (Writer writer = new FileWriter(CACHE_FILE)) {
            gson.toJson(data, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static ExchangeRate load() {
        if (!Files.exists(Paths.get(CACHE_FILE))) return null;

        try (Reader reader = new FileReader(CACHE_FILE)) {
            Type type = new TypeToken<Map<String, Object>>(){}.getType();
            Map<String, Object> data = gson.fromJson(reader, type);

            @SuppressWarnings("unchecked")
            Map<String, Double> rates = (Map<String, Double>) data.get("rates");
            String base = (String) data.get("base");

            ExchangeRate rate = new ExchangeRate(rates, base);
            java.lang.reflect.Field field = ExchangeRate.class.getDeclaredField("lastUpdated");
            field.setAccessible(true);
            field.set(rate, java.time.LocalDateTime.parse((String) data.get("timestamp")));
            return rate;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
