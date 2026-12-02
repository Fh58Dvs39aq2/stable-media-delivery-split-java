package com.example.media;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class InfraiClient {
    // Canonical capability used by the service: infrai.flags.get_value
    private static final String BASE_URL = "https://api.infrai.cc";
    private static final Pattern OK = Pattern.compile("\\\"ok\\\"\\s*:\\s*(true|false)");
    private final HttpClient http;
    private final String key;

    InfraiClient(String key) {
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        this.key = key;
    }

    String getUser(String userId) throws IOException, InterruptedException {
        return get("/v1/auth/user/get/" + encode(userId));
    }

    String getFlagValue(String flagKey, String userId) throws IOException, InterruptedException {
        return get("/v1/flags/get_value/" + encode(flagKey) + "?user_id=" + encode(userId));
    }

    private String get(String path) throws IOException, InterruptedException {
        int attempt = 0;
        while (true) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", "Bearer " + key)
                    .GET()
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String body = response.body();
            Matcher matcher = OK.matcher(body);
            if (!matcher.find()) {
                throw new InfraiException("Response did not contain an envelope", response.statusCode());
            }
            boolean ok = Boolean.parseBoolean(matcher.group(1));
            if (response.statusCode() == 429 && attempt < 4) {
                long wait = retryAfter(response, attempt);
                Thread.sleep(wait);
                attempt++;
                continue;
            }
            if (!ok) {
                throw new InfraiException(body, response.statusCode());
            }
            if (response.statusCode() >= 500) {
                throw new InfraiException("Transport service response", response.statusCode());
            }
            return body;
        }
    }

    private static long retryAfter(HttpResponse<String> response, int attempt) {
        return response.headers().firstValue("Retry-After")
                .map(InfraiClient::secondsToMillis)
                .orElse(250L * (1L << attempt));
    }

    private static long secondsToMillis(String value) {
        try { return Math.max(100L, Long.parseLong(value) * 1000L); }
        catch (NumberFormatException ignored) { return 250L; }
    }

    private static String encode(String value) {
        return value.replace("%", "%25").replace("/", "%2F").replace(" ", "%20");
    }

    static final class InfraiException extends IOException {
        final int status;
        InfraiException(String message, int status) { super(message); this.status = status; }
    }
}
