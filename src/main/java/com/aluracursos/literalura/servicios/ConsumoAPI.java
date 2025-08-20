package com.aluracursos.literalura.servicios;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ConsumoAPI {
    public String obtenerDatos(String enlace){
        // Crear cliente
        HttpClient client = HttpClient.newHttpClient();
        // Crear solicitud
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(enlace))
                .GET()
                .build();
        // Enviar la solicitud y recibir una respuesta
        HttpResponse<String> response = null;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("No se pudo contactar el servicio externo", e);
        }
        String json = response.body();
        return json;
    }
}
