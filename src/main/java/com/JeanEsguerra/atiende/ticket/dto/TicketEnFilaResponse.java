package com.JeanEsguerra.atiende.ticket.dto;

import java.util.List;

public record TicketEnFilaResponse(
        TicketRespuesta ticket,
        int puntaje,
        List<String> razones
) {
}

