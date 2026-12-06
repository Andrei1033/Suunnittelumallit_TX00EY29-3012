package org.example;

import java.io.IOException;


public class ExchangeRateClient {

    private final ApiFacade facade = new ApiFacade();

    public String getRate(String currencyCode) throws IOException {
        return facade.getAttributeValueFromJson(
                "https://api.fxratesapi.com/latest",
                currencyCode);
    }
}