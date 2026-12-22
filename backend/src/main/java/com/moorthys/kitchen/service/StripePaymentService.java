package com.moorthys.kitchen.service;

import com.moorthys.kitchen.entity.CustomerOrder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class StripePaymentService {

    @Value("${stripe.secret-key:}")
    private String secretKey;

    @Value("${stripe.success-url}")
    private String successUrl;

    @Value("${stripe.cancel-url}")
    private String cancelUrl;

    public String createCheckoutSession(CustomerOrder order) {
        if (secretKey == null || secretKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Stripe is not configured on the server");
        }

        Map<String, String> params = new LinkedHashMap<>();
        params.put("mode", "payment");
        params.put("success_url", successUrl + "&orderId=" + order.getId());
        params.put("cancel_url", cancelUrl + "&orderId=" + order.getId());
        params.put("customer_email", "");
        params.put("metadata[orderId]", String.valueOf(order.getId()));

        int index = 0;
        for (var item : order.getItems()) {
            String prefix = "line_items[" + index + "]";
            params.put(prefix + "[quantity]", String.valueOf(item.getQuantity()));
            params.put(prefix + "[price_data][currency]", "inr");
            params.put(prefix + "[price_data][unit_amount]",
                    String.valueOf(Math.round(item.getUnitPrice() * 100)));
            params.put(prefix + "[price_data][product_data][name]", item.getFoodName());
            index++;
        }

        String form = params.entrySet().stream()
                .filter(entry -> !entry.getKey().equals("customer_email")
                        || !entry.getValue().isBlank())
                .map(entry -> URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8)
                        + "=" + URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.stripe.com/v1/checkout/sessions"))
                .header("Authorization", "Bearer " + secretKey)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();

        try {
            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                String message = extractJsonString(response.body(), "message");
                if (message.isBlank()) {
                    message = "Unable to create Stripe checkout";
                }
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, message);
            }
            String url = extractJsonString(response.body(), "url");
            if (url.isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY, "Stripe checkout URL was not returned");
            }
            order.setStripeSessionId(extractJsonString(response.body(), "id"));
            return url;
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Unable to connect to Stripe", exception);
        }
    }

    public boolean isCheckoutPaid(CustomerOrder order) {
        if (secretKey == null || secretKey.isBlank()
                || order.getStripeSessionId() == null
                || order.getStripeSessionId().isBlank()) {
            return false;
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.stripe.com/v1/checkout/sessions/"
                        + URLEncoder.encode(order.getStripeSessionId(), StandardCharsets.UTF_8)))
                .header("Authorization", "Bearer " + secretKey)
                .GET()
                .build();

        try {
            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return false;
            }
            boolean paid = "paid".equalsIgnoreCase(
                    extractJsonString(response.body(), "payment_status"));
            if (paid) {
                String intentId = extractJsonString(response.body(), "payment_intent");
                order.setStripePaymentIntentId(intentId);
            }
            return paid;
        } catch (Exception exception) {
            return false;
        }
    }

    private String extractJsonString(String json, String key) {
        Matcher matcher = Pattern.compile(
                "\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]*)\"")
                .matcher(json);
        return matcher.find() ? matcher.group(1).replace("\\/", "/")
                .replace("\\u0026", "&") : "";
    }
}
