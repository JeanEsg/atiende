package com.JeanEsguerra.atiende.ticket.dto;

import com.JeanEsguerra.atiende.ticket.modelo.CanalTicket;
import com.JeanEsguerra.atiende.ticket.modelo.Categoria;
import com.JeanEsguerra.atiende.ticket.modelo.EstadoTicket;
import com.JeanEsguerra.atiende.ticket.modelo.PrioridadTicket;
import com.JeanEsguerra.atiende.ticket.modelo.Sentimiento;

import java.time.LocalDateTime;

public record TicketRespuesta(
        Long id,
        String clienteNombre,
        String clienteContacto,
        CanalTicket canal,
        String mensaje,
        EstadoTicket estado,
        PrioridadTicket prioridad,
        Categoria categoria,
        Sentimiento sentimiento,
        String resumen,
        Integer numeroPedido,
        LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion
) {
    public TicketRespuesta(
            Long id,
            String clienteNombre,
            String clienteContacto,
            CanalTicket canal,
            String mensaje,
            EstadoTicket estado,
            PrioridadTicket prioridad,
            LocalDateTime fechaCreacion,
            LocalDateTime fechaActualizacion
    ) {
        this(id, clienteNombre, clienteContacto, canal, mensaje, estado, prioridad, null, null, null, null, fechaCreacion, fechaActualizacion);
    }
}
