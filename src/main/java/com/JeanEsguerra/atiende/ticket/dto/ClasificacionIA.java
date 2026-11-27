package com.JeanEsguerra.atiende.ticket.dto;

import com.JeanEsguerra.atiende.ticket.modelo.Categoria;
import com.JeanEsguerra.atiende.ticket.modelo.PrioridadTicket;
import com.JeanEsguerra.atiende.ticket.modelo.Sentimiento;

public record ClasificacionIA(
        Categoria categoria,
        PrioridadTicket prioridad,
        Sentimiento sentimiento,
        String resumen,
        Integer numeroPedido,
        String fechaLimite
) {
    public boolean estaCompleta() {
        return categoria != null
                && prioridad != null
                && sentimiento != null
                && resumen != null
                && !resumen.isBlank();
    }
}

