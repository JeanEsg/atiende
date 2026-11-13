package com.JeanEsguerra.atiende.ticket.dto;

import com.JeanEsguerra.atiende.ia.dto.FacturaIA;

public record ClasificacionRespuesta(
        TicketRespuesta ticket,
        FacturaIA factura
) {
}

