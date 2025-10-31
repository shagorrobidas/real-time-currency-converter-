package com.currencyconverter.controller;

import com.currencyconverter.model.Currency;
import com.currencyconverter.model.ExchangeRate;
import com.currencyconverter.service.ExchangeRateService;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.*;
import java.util.concurrent.Executors;

public class ConverterController implements Initializable {

    @FXML private TextField amountField;
    @FXML private TextField resultField;
    @FXML private ComboBox<Currency> fromCurrency;
    @FXML private ComboBox<Currency> toCurrency;
    @FXML private ImageView fromFlag;
    @FXML private ImageView toFlag;
    @FXML private Label statusLabel;

    private ExchangeRateService service = new ExchangeRateService();
    private ExchangeRate currentRates;
    private Map<String, Currency> currencyMap = new HashMap<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadCurrencies();
        setupListeners();
        loadRates("USD");
    }

    private void loadCurrencies() {
        try (InputStream is = getClass().getResourceAsStream("/currencies.json");
             InputStreamReader reader = new InputStreamReader(is)) {

            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            List<Currency> list = new ArrayList<>();

            for (String code : json.keySet()) {
                JsonObject obj = json.getAsJsonObject(code);
                String name = obj.get("name").getAsString();
                String flag = obj.get("flag").getAsString();
                Currency curr = new Currency(code, name, flag);
                currencyMap.put(code, curr);
                list.add(curr);
            }

            list.sort(Comparator.comparing(Currency::getCode));
            fromCurrency.setItems(FXCollections.observableArrayList(list));
            toCurrency.setItems(FXCollections.observableArrayList(list));

            fromCurrency.getSelectionModel().select(currencyMap.get("USD"));
            toCurrency.getSelectionModel().select(currencyMap.get("EUR"));

            updateFlags();

        } catch (Exception e) {
            statusLabel.setText("Error loading currencies");
            e.printStackTrace();
        }
    }

    private void setupListeners() {
        fromCurrency.setOnAction(e -> {
            updateFlags();
            convert();
            reloadRatesIfNeeded();
        });
        toCurrency.setOnAction(e -> {
            updateFlags();
            convert();
        });
        amountField.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.isEmpty() && newVal.matches("\\d*\\.?\\d*")) {
                convert();
            } else if (newVal.isEmpty()) {
                resultField.setText("");
            }
        });
    }

    private void reloadRatesIfNeeded() {
        String base = fromCurrency.getValue().getCode();
        if (currentRates == null || !currentRates.getBase().equals(base)) {
            loadRates(base);
        }
    }

    private void loadRates(String base) {
        statusLabel.setText("Fetching live rates...");
        Executors.newSingleThreadExecutor().execute(() -> {
            ExchangeRate rates = service.fetchRates(base);
            Platform.runLater(() -> {
                currentRates = rates;
                if (rates != null) {
                    statusLabel.setText("Updated: " + rates.getLastUpdated().toLocalTime());
                    convert();
                } else {
                    statusLabel.setText("Offline: Using cached rates");
                }
            });
        });
    }

    private void convert() {
        if (currentRates == null || amountField.getText().isEmpty()) return;

        try {
            double amount = Double.parseDouble(amountField.getText());
            String to = toCurrency.getValue().getCode();
            double result = currentRates.convert(amount, currentRates.getBase(), to);
            resultField.setText(String.format("%.4f", result));
        } catch (Exception e) {
            resultField.setText("Error");
        }
    }

    private void updateFlags() {
        Currency from = fromCurrency.getValue();
        Currency to = toCurrency.getValue();
        if (from != null) {
            fromFlag.setImage(loadFlag(from.getFlag()));
        }
        if (to != null) {
            toFlag.setImage(loadFlag(to.getFlag()));
        }
    }

    private Image loadFlag(String flagName) {
        try (InputStream is = getClass().getResourceAsStream("/flags/" + flagName)) {
            if (is != null) return new Image(is);
        } catch (Exception e) {}
        return null;
    }

    @FXML
    private void swapCurrencies() {
        Currency temp = fromCurrency.getValue();
        fromCurrency.setValue(toCurrency.getValue());
        toCurrency.setValue(temp);
        updateFlags();
        reloadRatesIfNeeded();
    }
}
