package org.example;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;


public class ApiFacade {

    public String getAttributeValueFromJson(String urlString, String attributeName)
            throws IllegalArgumentException, IOException {

        if (urlString == null || urlString.isBlank()) {
            throw new IllegalArgumentException("URL must not be null or empty.");
        }
        if (attributeName == null || attributeName.isBlank()) {
            throw new IllegalArgumentException("Attribute name must not be null or empty.");
        }

        String json = fetchJson(urlString);

        Object parsed;
        try {
            parsed = new JSONParser().parse(json);
        } catch (ParseException e) {
            throw new IOException("Failed to parse JSON response from: " + urlString, e);
        }

        Object value = findAttribute(parsed, attributeName);
        if (value == null) {
            throw new IllegalArgumentException(
                    "Attribute '" + attributeName + "' not found in JSON response from " + urlString);
        }
        return String.valueOf(value);
    }

    private String fetchJson(String urlString) throws IOException {
        HttpURLConnection con = null;
        try {
            URL url = new URL(urlString);
            con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setRequestProperty("Accept", "application/json");
            con.setConnectTimeout(10_000);
            con.setReadTimeout(10_000);

            int status = con.getResponseCode();
            if (status < 200 || status >= 300) {
                throw new IOException("HTTP request failed with status " + status
                        + " for URL: " + urlString);
            }

            try (BufferedReader in = new BufferedReader(
                    new InputStreamReader(con.getInputStream(), "UTF-8"))) {
                StringBuilder content = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    content.append(line);
                }
                return content.toString();
            }
        } catch (MalformedURLException e) {
            throw new IOException("Invalid URL: " + urlString, e);
        } finally {
            if (con != null) {
                con.disconnect();
            }
        }
    }

    private Object findAttribute(Object node, String attributeName) {
        if (node instanceof JSONObject obj) {
            if (obj.containsKey(attributeName)) {
                return obj.get(attributeName);
            }
            for (Object value : obj.values()) {
                Object found = findAttribute(value, attributeName);
                if (found != null) {
                    return found;
                }
            }
        } else if (node instanceof JSONArray arr) {
            for (Object element : arr) {
                Object found = findAttribute(element, attributeName);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}