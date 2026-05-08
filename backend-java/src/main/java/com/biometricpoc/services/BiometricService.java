package com.biometricpoc.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class BiometricService {

    private static final String FASTAPI_URL = "http://localhost:8000";
    private final HttpClient client = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .build();
    private final ObjectMapper mapper = new ObjectMapper();

    private JsonNode safeParseJson(String body, int statusCode) {
        try {
            return mapper.readTree(body);
        } catch (Exception e) {
            System.err.println("[Javalin] Respuesta no-JSON de FastAPI (status " + statusCode + "): " + body);
            ObjectNode node = mapper.createObjectNode();
            node.put("error", "FastAPI error " + statusCode + ": " + body);
            node.put("success", false);
            node.put("matched", false);
            return node;
        }
    }

    public JsonNode enroll(String name, String document) throws Exception {
        var bodyMap = new java.util.HashMap<String, String>();
        bodyMap.put("name", name);
        bodyMap.put("document", document);
        var bodyStr = mapper.writeValueAsString(bodyMap);
        var bodyBytes = bodyStr.getBytes(StandardCharsets.UTF_8);

        System.out.println("[Javalin] POST /enroll → FastAPI: " + bodyStr);

        var request = HttpRequest.newBuilder()
                .uri(URI.create(FASTAPI_URL + "/enroll/"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofByteArray(bodyBytes))
                .build();

        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("[Javalin] FastAPI status: " + response.statusCode());
        System.out.println("[Javalin] FastAPI response: " + response.body());
        return safeParseJson(response.body(), response.statusCode());
    }

    public JsonNode verify() throws Exception {
        System.out.println("[Javalin] POST /verify → FastAPI");

        var request = HttpRequest.newBuilder()
                .uri(URI.create(FASTAPI_URL + "/verify/"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        var response = client.send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println("[Javalin] FastAPI status: " + response.statusCode());
        System.out.println("[Javalin] FastAPI response: " + response.body());
        return safeParseJson(response.body(), response.statusCode());
    }

    public JsonNode servicesStatus() {
        ObjectNode result = mapper.createObjectNode();
        try {
            var r = client.send(HttpRequest.newBuilder()
                            .uri(URI.create("http://localhost:8000/status"))
                            .version(HttpClient.Version.HTTP_1_1).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            result.put("fastapi", r.statusCode() == 200 ? "ok" : "error");
        } catch (Exception e) {
            result.put("fastapi", "error");
        }
        try {
            var r = client.send(HttpRequest.newBuilder()
                            .uri(URI.create("http://localhost:8765/status"))
                            .version(HttpClient.Version.HTTP_1_1).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            result.put("native", r.statusCode() == 200 ? "ok" : "error");
        } catch (Exception e) {
            result.put("native", "error");
        }
        return result;
    }
}