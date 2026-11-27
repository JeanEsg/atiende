package com.JeanEsguerra.atiende.automatizacion;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "atiende.automatizacion")
public record AutomatizacionProperties(
        long intervaloMs,
        int lote,
        int maxIntentos
) {
    public AutomatizacionProperties {
        if (intervaloMs <= 0) {
            intervaloMs = 20000;
        }
        if (lote <= 0) {
            lote = 5;
        }
        if (maxIntentos <= 0) {
            maxIntentos = 3;
        }
    }
}

