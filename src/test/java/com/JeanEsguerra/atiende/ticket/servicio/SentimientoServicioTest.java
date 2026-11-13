package com.JeanEsguerra.atiende.ticket.servicio;

import com.JeanEsguerra.atiende.ia.AsistenteIA;
import com.JeanEsguerra.atiende.ia.BibliotecaPrompts;
import com.JeanEsguerra.atiende.ia.dto.RespuestaIA;
import com.JeanEsguerra.atiende.ia.excepcion.RespuestaIaInvalidaException;
import com.JeanEsguerra.atiende.ticket.dto.AnalisisSentimientoRespuesta;
import com.JeanEsguerra.atiende.ticket.excepcion.TicketNoEncontradoException;
import com.JeanEsguerra.atiende.ticket.modelo.CanalTicket;
import com.JeanEsguerra.atiende.ticket.modelo.EstadoTicket;
import com.JeanEsguerra.atiende.ticket.modelo.PrioridadTicket;
import com.JeanEsguerra.atiende.ticket.modelo.Sentimiento;
import com.JeanEsguerra.atiende.ticket.modelo.Ticket;
import com.JeanEsguerra.atiende.ticket.repositorio.TicketRepositorio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SentimientoServicioTest {

    @Mock
    private TicketRepositorio ticketRepositorio;

    @Mock
    private AsistenteIA asistenteIA;

    private SentimientoServicio sentimientoServicio;

    @BeforeEach
    void setUp() {
        sentimientoServicio = new SentimientoServicio(ticketRepositorio, asistenteIA, new BibliotecaPrompts());
    }

    @Test
    @DisplayName("analizarSentimiento_ticketExistente_retornaAnalisisSentimiento")
    void analizarSentimiento_ticketExistente_retornaAnalisisSentimiento() {
        Long id = 1L;
        Ticket ticket = new Ticket(
                id,
                "Laura",
                "laura@correo.com",
                CanalTicket.WHATSAPP,
                "Mi café llegó frío y tarde, estoy muy disgustada",
                EstadoTicket.ABIERTO,
                PrioridadTicket.MEDIA,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(ticketRepositorio.findById(id)).thenReturn(Optional.of(ticket));
        when(asistenteIA.completar(anyString(), anyString())).thenReturn(
                new RespuestaIA("MOLESTO", "openai", "gemini-3.5-flash-lite", 20, 2, new BigDecimal("0.00001"), 120L)
        );

        AnalisisSentimientoRespuesta respuesta = sentimientoServicio.analizarSentimiento(id);

        assertNotNull(respuesta);
        assertEquals(Sentimiento.MOLESTO, respuesta.sentimiento());
        assertEquals("openai", respuesta.proveedor());
        assertEquals("gemini-3.5-flash-lite", respuesta.modelo());
        assertEquals(20, respuesta.tokensEntrada());
        assertEquals(2, respuesta.tokensSalida());
        assertEquals(120L, respuesta.milisegundos());
    }

    @Test
    @DisplayName("analizarSentimiento_ticketInexistente_lanzaTicketNoEncontradoException")
    void analizarSentimiento_ticketInexistente_lanzaTicketNoEncontradoException() {
        Long id = 99L;
        when(ticketRepositorio.findById(id)).thenReturn(Optional.empty());

        assertThrows(
                TicketNoEncontradoException.class,
                () -> sentimientoServicio.analizarSentimiento(id)
        );
    }

    @Test
    @DisplayName("analizarSentimiento_respuestaInvalidaIA_lanzaRespuestaIaInvalidaException")
    void analizarSentimiento_respuestaInvalidaIA_lanzaRespuestaIaInvalidaException() {
        Long id = 1L;
        Ticket ticket = new Ticket(
                id,
                "Laura",
                "laura@correo.com",
                CanalTicket.WHATSAPP,
                "Mensaje",
                EstadoTicket.ABIERTO,
                PrioridadTicket.MEDIA,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(ticketRepositorio.findById(id)).thenReturn(Optional.of(ticket));
        when(asistenteIA.completar(anyString(), anyString())).thenReturn(
                new RespuestaIA("NO_SE", "openai", "gemini-3.5-flash-lite", 10, 2, BigDecimal.ZERO, 50L)
        );

        assertThrows(
                RespuestaIaInvalidaException.class,
                () -> sentimientoServicio.analizarSentimiento(id)
        );
    }
}

