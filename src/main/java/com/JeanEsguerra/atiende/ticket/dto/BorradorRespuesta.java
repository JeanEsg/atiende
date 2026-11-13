package com.JeanEsguerra.atiende.ticket.dto;

import com.JeanEsguerra.atiende.ia.dto.FacturaIA;

public record BorradorRespuesta(
        String asunto,
        String cuerpo,
        FacturaIA factura
) {
}

