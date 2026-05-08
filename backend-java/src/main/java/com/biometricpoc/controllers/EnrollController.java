package com.biometricpoc.controllers;

import com.biometricpoc.models.EnrollRequest;
import com.biometricpoc.services.BiometricService;
import io.javalin.http.Context;

public class EnrollController {

    private static final BiometricService service = new BiometricService();

    public static void enroll(Context ctx) {
        try {
            System.out.println("[Javalin] Body recibido: " + ctx.body());
            var body = ctx.bodyAsClass(EnrollRequest.class);
            System.out.println("[Javalin] Name: " + body.name + " Doc: " + body.document);

            if (body.name == null || body.name.isBlank()) {
                ctx.status(400).json("{\"error\":\"nombre requerido\"}");
                return;
            }
            if (body.document == null || body.document.isBlank()) {
                ctx.status(400).json("{\"error\":\"documento requerido\"}");
                return;
            }

            var result = service.enroll(body.name, body.document);
            ctx.json(result.toString());

        } catch (Exception e) {
            System.err.println("[Javalin] Error en enroll: " + e.getMessage());
            ctx.status(500).json("{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

}