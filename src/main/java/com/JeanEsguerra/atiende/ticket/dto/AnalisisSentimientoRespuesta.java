package com.JeanEsguerra.atiende.ticket.dto;

import com.JeanEsguerra.atiende.ticket.modelo.Sentimiento;

import java.math.BigDecimal;

public record AnalisisSentimientoRespuesta(
        Sentimiento sentimiento,
        String proveedor,
        String modelo,
        int tokensEntrada,
        int tokensSalida,
        BigDecimal costoEstimado,
        long milisegundos
) {
}

