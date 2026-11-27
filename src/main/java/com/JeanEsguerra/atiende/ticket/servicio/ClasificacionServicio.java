package com.JeanEsguerra.atiende.ticket.servicio;

import com.JeanEsguerra.atiende.ia.AsistenteIA;
import com.JeanEsguerra.atiende.ia.BibliotecaPrompts;
import com.JeanEsguerra.atiende.ia.LectorJsonIA;
import com.JeanEsguerra.atiende.ia.dto.FacturaIA;
import com.JeanEsguerra.atiende.ia.dto.RespuestaIA;
import com.JeanEsguerra.atiende.ia.excepcion.RespuestaIaInvalidaException;
import com.JeanEsguerra.atiende.ticket.dto.ClasificacionIA;
import com.JeanEsguerra.atiende.ticket.dto.ClasificacionRespuesta;
import com.JeanEsguerra.atiende.ticket.dto.TicketRespuesta;
import com.JeanEsguerra.atiende.ticket.excepcion.TicketNoEncontradoException;
import com.JeanEsguerra.atiende.ticket.modelo.Ticket;
import com.JeanEsguerra.atiende.ticket.repositorio.TicketRepositorio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ClasificacionServicio {

    private static final Logger log = LoggerFactory.getLogger(ClasificacionServicio.class);
    private static final int MAXIMO_DIAS_FECHA_LIMITE = 60;

    private final TicketRepositorio ticketRepositorio;
    private final AsistenteIA asistenteIA;
    private final BibliotecaPrompts bibliotecaPrompts;
    private final LectorJsonIA lectorJsonIA;
    private final TicketServicio ticketServicio;

    public ClasificacionServicio(
            TicketRepositorio ticketRepositorio,
            AsistenteIA asistenteIA,
            BibliotecaPrompts bibliotecaPrompts,
            LectorJsonIA lectorJsonIA,
            TicketServicio ticketServicio
    ) {
        this.ticketRepositorio = ticketRepositorio;
        this.asistenteIA = asistenteIA;
        this.bibliotecaPrompts = bibliotecaPrompts;
        this.lectorJsonIA = lectorJsonIA;
        this.ticketServicio = ticketServicio;
    }

    @Transactional
    public ClasificacionRespuesta clasificar(Long id) {
        Ticket ticket = ticketRepositorio.findById(id)
                .orElseThrow(() -> new TicketNoEncontradoException(id));

        LocalDate hoy = ticket.getFechaCreacion() != null
                ? ticket.getFechaCreacion().toLocalDate()
                : LocalDate.now();
        LocalDate manana = hoy.plusDays(1);

        String instrucciones = bibliotecaPrompts.cargar(
                "clasificacion",
                Map.of("hoy", hoy.toString(), "manana", manana.toString())
        );
        RespuestaIA respuestaIA = asistenteIA.completar(instrucciones, ticket.getMensaje());

        ClasificacionIA clasificacion = lectorJsonIA.leer(respuestaIA, ClasificacionIA.class);
        if (!clasificacion.estaCompleta()) {
            throw new RespuestaIaInvalidaException("La clasificación devuelta por la IA no está completa");
        }

        Integer numeroPedido = clasificacion.numeroPedido();
        if (numeroPedido != null && !apareceComoPalabraCompleta(numeroPedido, ticket.getMensaje())) {
            numeroPedido = null;
        }

        LocalDate fechaLimite = extraerFechaLimiteValida(clasificacion.fechaLimite(), hoy);

        TicketRespuesta ticketActualizado = ticketServicio.aplicarClasificacion(id, clasificacion, numeroPedido, fechaLimite);

        return new ClasificacionRespuesta(ticketActualizado, FacturaIA.de(respuestaIA));
    }

    private LocalDate extraerFechaLimiteValida(String fechaTexto, LocalDate hoy) {
        if (fechaTexto == null || fechaTexto.isBlank()) {
            return null;
        }
        try {
            LocalDate fecha = LocalDate.parse(fechaTexto.trim());
            if (fecha.isBefore(hoy) || fecha.isAfter(hoy.plusDays(MAXIMO_DIAS_FECHA_LIMITE))) {
                return null;
            }
            return fecha;
        } catch (DateTimeParseException ex) {
            log.warn("Fecha límite con formato inválido devuelta por la IA; se descarta");
            return null;
        }
    }

    private boolean apareceComoPalabraCompleta(Integer numeroPedido, String mensaje) {
        if (mensaje == null || numeroPedido == null) {
            return false;
        }
        Pattern pattern = Pattern.compile("\\b" + Pattern.quote(String.valueOf(numeroPedido)) + "\\b");
        Matcher matcher = pattern.matcher(mensaje);
        return matcher.find();
    }
}

