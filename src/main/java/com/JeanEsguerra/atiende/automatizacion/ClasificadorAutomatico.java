package com.JeanEsguerra.atiende.automatizacion;

import com.JeanEsguerra.atiende.ia.excepcion.IaNoDisponibleException;
import com.JeanEsguerra.atiende.ia.excepcion.RespuestaIaInvalidaException;
import com.JeanEsguerra.atiende.ticket.dto.TicketRespuesta;
import com.JeanEsguerra.atiende.ticket.servicio.ClasificacionServicio;
import com.JeanEsguerra.atiende.ticket.servicio.TicketServicio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ClasificadorAutomatico {

    private static final Logger log = LoggerFactory.getLogger(ClasificadorAutomatico.class);

    private final TicketServicio ticketServicio;
    private final ClasificacionServicio clasificacionServicio;
    private final AutomatizacionProperties propiedades;

    public ClasificadorAutomatico(
            TicketServicio ticketServicio,
            ClasificacionServicio clasificacionServicio,
            AutomatizacionProperties propiedades
    ) {
        this.ticketServicio = ticketServicio;
        this.clasificacionServicio = clasificacionServicio;
        this.propiedades = propiedades;
    }

    @Scheduled(fixedDelayString = "${atiende.automatizacion.intervalo-ms}")
    public void clasificarPendientes() {
        List<TicketRespuesta> pendientes = ticketServicio.pendientesDeClasificar(propiedades.lote());
        if (pendientes.isEmpty()) {
            return;
        }

        for (TicketRespuesta ticket : pendientes) {
            try {
                clasificacionServicio.clasificar(ticket.id());
            } catch (RespuestaIaInvalidaException ex) {
                log.warn("Respuesta inválida de IA al clasificar ticket {}: {}", ticket.id(), ex.getMessage());
                ticketServicio.registrarFalloIA(ticket.id(), propiedades.maxIntentos());
            } catch (IaNoDisponibleException ex) {
                log.warn("IA no disponible al clasificar ticket {}; se detiene el lote sin sumar intentos", ticket.id());
                break;
            } catch (RuntimeException ex) {
                log.error("Error inesperado al clasificar automáticamente el ticket {}: {}", ticket.id(), ex.getMessage());
            }
        }
    }
}

