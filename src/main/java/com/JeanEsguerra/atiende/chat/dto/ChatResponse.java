package com.JeanEsguerra.atiende.chat.dto;

import com.JeanEsguerra.atiende.ia.dto.FacturaIA;

public record ChatResponse(
        String respuesta,
        boolean escalado,
        Long ticketId,
        FacturaIA factura
) {
}

