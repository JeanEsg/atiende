package com.JeanEsguerra.atiende.reporte.servicio;

import com.JeanEsguerra.atiende.ia.AsistenteIA;
import com.JeanEsguerra.atiende.ia.BibliotecaPrompts;
import com.JeanEsguerra.atiende.ia.dto.FacturaIA;
import com.JeanEsguerra.atiende.ia.dto.RespuestaIA;
import com.JeanEsguerra.atiende.ia.excepcion.RespuestaIaInvalidaException;
import com.JeanEsguerra.atiende.reporte.dto.CifrasSemana;
import com.JeanEsguerra.atiende.reporte.dto.ReporteSemanalResponse;
import com.JeanEsguerra.atiende.ticket.dto.TicketRespuesta;
import com.JeanEsguerra.atiende.ticket.modelo.CanalTicket;
import com.JeanEsguerra.atiende.ticket.modelo.EstadoIA;
import com.JeanEsguerra.atiende.ticket.servicio.TicketServicio;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class ReporteService {

    private static final String SIN_CLASIFICAR = "SIN_CLASIFICAR";

    private final TicketServicio ticketServicio;
    private final AsistenteIA asistenteIA;
    private final BibliotecaPrompts bibliotecaPrompts;

    public ReporteService(
            TicketServicio ticketServicio,
            AsistenteIA asistenteIA,
            BibliotecaPrompts bibliotecaPrompts
    ) {
        this.ticketServicio = ticketServicio;
        this.asistenteIA = asistenteIA;
        this.bibliotecaPrompts = bibliotecaPrompts;
    }

    public ReporteSemanalResponse generarSemanal() {
        LocalDateTime hasta = LocalDateTime.now();
        LocalDateTime desde = hasta.minusDays(7);

        List<TicketRespuesta> tickets = ticketServicio.creadosDesde(desde);
        CifrasSemana cifras = calcularCifras(tickets);

        String instrucciones = bibliotecaPrompts.cargar("reporte-semanal");
        RespuestaIA respuestaIA = asistenteIA.completar(instrucciones, cifras.comoTexto());
        if (respuestaIA == null || respuestaIA.texto() == null || respuestaIA.texto().isBlank()) {
            throw new RespuestaIaInvalidaException("El resumen ejecutivo devuelto por la IA está vacío");
        }

        return new ReporteSemanalResponse(
                desde.toLocalDate(),
                hasta.toLocalDate(),
                cifras,
                respuestaIA.texto().strip(),
                FacturaIA.de(respuestaIA)
        );
    }

    public CifrasSemana calcularCifras(List<TicketRespuesta> tickets) {
        Map<String, Long> porCategoria = new TreeMap<>();
        Map<String, Long> porPrioridad = new TreeMap<>();
        Map<String, Long> porSentimiento = new TreeMap<>();
        long escaladosPorChatbot = 0;
        long sinClasificar = 0;

        for (TicketRespuesta ticket : tickets) {
            String categoria = ticket.categoria() != null ? ticket.categoria().name() : SIN_CLASIFICAR;
            String prioridad = ticket.prioridad() != null ? ticket.prioridad().name() : SIN_CLASIFICAR;
            String sentimiento = ticket.sentimiento() != null ? ticket.sentimiento().name() : SIN_CLASIFICAR;

            porCategoria.merge(categoria, 1L, Long::sum);
            porPrioridad.merge(prioridad, 1L, Long::sum);
            porSentimiento.merge(sentimiento, 1L, Long::sum);

            if (ticket.canal() == CanalTicket.CHAT_WEB) {
                escaladosPorChatbot++;
            }
            if (ticket.estadoIA() != EstadoIA.CLASIFICADO) {
                sinClasificar++;
            }
        }

        return new CifrasSemana(
                tickets.size(),
                Collections.unmodifiableMap(porCategoria),
                Collections.unmodifiableMap(porPrioridad),
                Collections.unmodifiableMap(porSentimiento),
                escaladosPorChatbot,
                sinClasificar
        );
    }
}

