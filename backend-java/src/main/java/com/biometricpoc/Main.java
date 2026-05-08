package com.biometricpoc;

import com.biometricpoc.controllers.EnrollController;
import com.biometricpoc.controllers.VerifyController;
import com.biometricpoc.services.BiometricService;
import io.javalin.Javalin;
import io.javalin.plugin.bundled.CorsPluginConfig;

public class Main {
    public static void main(String[] args) {
        var app = Javalin.create(config -> {
            config.bundledPlugins.enableCors(cors ->
                    cors.addRule(CorsPluginConfig.CorsRule::anyHost)
            );
        }).start(7000);

        var service = new BiometricService();

        app.get("/api/status", ctx ->
                ctx.json("{\"service\":\"javalin\",\"status\":\"ok\"}")
        );

        app.get("/api/services/status", ctx -> {
            try {
                ctx.json(service.servicesStatus().toString());
            } catch (Exception e) {
                ctx.status(500).json("{\"error\":\"" + e.getMessage() + "\"}");
            }
        });

        app.post("/api/enroll", EnrollController::enroll);
        app.post("/api/verify", VerifyController::verify);

        System.out.println("[Javalin] Corriendo en http://localhost:7000");
    }
}