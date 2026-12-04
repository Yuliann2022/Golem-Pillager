
package com.golempillager;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public class GolemAIClient {

    private static final String API_URL = "http://127.0.0.1:8000";

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    private static CompletableFuture<String> post(
            String endpoint,
            JsonObject data
    ) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + endpoint))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(data.toString()))
                .build();

        return CLIENT.sendAsync(
                request,
                HttpResponse.BodyHandlers.ofString()
        ).thenApply(response -> {
            if (response.statusCode() != 200) {
                throw new RuntimeException(
                        "Error de API: " + response.statusCode()
                );
            }
            return response.body();
        });
    }

    public static CompletableFuture<String> decide(
            String golemId,
            double distance,
            boolean hasShield,
            boolean usesRanged,
            boolean elevated
    ) {
        JsonObject observation = new JsonObject();
        observation.addProperty("distance", distance);
        observation.addProperty("has_shield", hasShield);
        observation.addProperty("uses_ranged", usesRanged);
        observation.addProperty("elevated", elevated);

        JsonObject data = new JsonObject();
        data.addProperty("golem_id", golemId);
        data.add("observation", observation);

        return post("/decide", data)
                .thenApply(response -> {
                    JsonObject result = JsonParser.parseString(response)
                            .getAsJsonObject();
                    return result.get("action").getAsString();
                });
    }


    public static CompletableFuture<String> learn(
            String golemId,
            double distance,
            boolean hasShield,
            boolean usesRanged,
            boolean elevated,
            String action,
            double reward
    ) {
        return learn(
                golemId,
                distance,
                hasShield,
                usesRanged,
                elevated,
                action,
                reward,
                distance,
                hasShield,
                usesRanged,
                elevated
        );
    }

    public static CompletableFuture<String> learn(
            String golemId,
            double distance,
            boolean hasShield,
            boolean usesRanged,
            boolean elevated,
            String action,
            double reward,
            double nextDistance,
            boolean nextHasShield,
            boolean nextUsesRanged,
            boolean nextElevated
    ) {
        JsonObject observation = new JsonObject();
        observation.addProperty("distance", distance);
        observation.addProperty("has_shield", hasShield);
        observation.addProperty("uses_ranged", usesRanged);
        observation.addProperty("elevated", elevated);

        JsonObject nextObservation = new JsonObject();
        nextObservation.addProperty("distance", nextDistance);
        nextObservation.addProperty("has_shield", nextHasShield);
        nextObservation.addProperty("uses_ranged", nextUsesRanged);
        nextObservation.addProperty("elevated", nextElevated);

        JsonObject data = new JsonObject();
        data.addProperty("golem_id", golemId);
        data.add("observation", observation);
        data.addProperty("action", action);
        data.addProperty("reward", reward);
        data.add("next_observation", nextObservation);

        return post("/learn", data);
    }


    public static CompletableFuture<String> deleteMemory(String golemId) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + "/memory/" + golemId))
                .timeout(Duration.ofSeconds(5))
                .DELETE()
                .build();

        return CLIENT.sendAsync(
                request,
                HttpResponse.BodyHandlers.ofString()
        ).thenApply(HttpResponse::body);
    }
}

