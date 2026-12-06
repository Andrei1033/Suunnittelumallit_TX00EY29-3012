package org.example;

import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println(" 1. Chuck Norris joke (via facade)");
        System.out.println("=========================================");
        try {
            JokeClient jokeClient = new JokeClient();
            System.out.println(jokeClient.getRandomJoke());
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("ERROR: " + e.getMessage());
        }

        System.out.println();
        System.out.println("=========================================");
        System.out.println(" 2. Exchange rates (via facade)");
        System.out.println("=========================================");
        try {
            ExchangeRateClient fx = new ExchangeRateClient();
            System.out.println("1 USD = " + fx.getRate("EUR") + " EUR");
            System.out.println("1 USD = " + fx.getRate("GBP") + " GBP");
            System.out.println("1 USD = " + fx.getRate("JPY") + " JPY");
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("ERROR: " + e.getMessage());
        }

        System.out.println();
        System.out.println("=========================================");
        System.out.println(" 3. Error handling: attribute not found");
        System.out.println("=========================================");
        try {
            new ApiFacade().getAttributeValueFromJson(
                    "https://api.chucknorris.io/jokes/random", "nonExistingKey");
        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected IllegalArgumentException: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Unexpected IOException: " + e.getMessage());
        }

        System.out.println();
        System.out.println("=========================================");
        System.out.println(" 4. Error handling: invalid URL");
        System.out.println("=========================================");
        try {
            new ApiFacade().getAttributeValueFromJson("ht!tp://not-a-valid-url", "value");
        } catch (IOException e) {
            System.out.println("Caught expected IOException: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Unexpected IllegalArgumentException: " + e.getMessage());
        }

        System.out.println();
        System.out.println("=========================================");
        System.out.println(" 5. Error handling: failing HTTP request (404)");
        System.out.println("=========================================");
        try {
            new ApiFacade().getAttributeValueFromJson(
                    "https://api.chucknorris.io/this-does-not-exist", "value");
        } catch (IOException e) {
            System.out.println("Caught expected IOException: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Unexpected IllegalArgumentException: " + e.getMessage());
        }
    }
}