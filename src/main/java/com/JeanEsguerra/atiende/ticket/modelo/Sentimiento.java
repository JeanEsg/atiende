package com.JeanEsguerra.atiende.ticket.modelo;

import com.JeanEsguerra.atiende.ia.excepcion.RespuestaIaInvalidaException;

import java.util.Locale;

public enum Sentimiento {
    MOLESTO,
    NEUTRAL,
    CONTENTO;

    public static Sentimiento desdeTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new RespuestaIaInvalidaException("La IA devolvió una respuesta vacía");
        }

        String normalizado = texto.trim()
                .replace("`", "")
                .replace("\"", "")
                .replace("'", "")
                .toUpperCase(Locale.ROOT);

        for (Sentimiento sentimiento : values()) {
            if (sentimiento.name().equals(normalizado)) {
                return sentimiento;
            }
        }

        throw new RespuestaIaInvalidaException("Sentimiento inválido devuelto por la IA: " + texto);
    }
}

