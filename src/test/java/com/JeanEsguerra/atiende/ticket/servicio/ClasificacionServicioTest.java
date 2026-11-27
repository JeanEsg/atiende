package com.JeanEsguerra.atiende.ticket.servicio;

import com.JeanEsguerra.atiende.ia.AsistenteIA;
import com.JeanEsguerra.atiende.ia.BibliotecaPrompts;
import com.JeanEsguerra.atiende.ia.LectorJsonIA;
import com.JeanEsguerra.atiende.ia.dto.RespuestaIA;
import com.JeanEsguerra.atiende.ticket.dto.ClasificacionIA;
import com.JeanEsguerra.atiende.ticket.dto.ClasificacionRespuesta;
import com.JeanEsguerra.atiende.ticket.dto.TicketRespuesta;
import com.JeanEsguerra.atiende.ticket.modelo.CanalTicket;
import com.JeanEsguerra.atiende.ticket.modelo.Categoria;
import com.JeanEsguerra.atiende.ticket.modelo.EstadoIA;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClasificacionServicioTest {

    @Mock
    private TicketRepositorio ticketRepositorio;

    @Mock
    private AsistenteIA asistenteIA;

    @Mock
    private BibliotecaPrompts bibliotecaPrompts;

    @Mock
    private LectorJsonIA lectorJsonIA;

    @Mock
    private TicketServicio ticketServicio;

    private ClasificacionServicio clasificacionServicio;

    @BeforeEach
    void setUp() {
        clasificacionServicio = new ClasificacionServicio(
                ticketRepositorio,
                asistenteIA,
                bibliotecaPrompts,
                lectorJsonIA,
                ticketServicio
        );
    }

    @Test
    @DisplayName("clasificar_mensajeConNumeroPedidoValido_aplicaNumeroPedidoYClasificacion")
    void clasificar_mensajeConNumeroPedidoValido_aplicaNumeroPedidoYClasificacion() {
        Long id = 1L;
        Ticket ticket = new Ticket(
                id,
                "Laura",
                "laura@correo.com",
                CanalTicket.WHATSAPP,
                "Mi café del pedido 1045 llegó frío y tarde",
                EstadoTicket.ABIERTO,
                PrioridadTicket.MEDIA,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(ticketRepositorio.findById(id)).thenReturn(Optional.of(ticket));
        when(bibliotecaPrompts.cargar(eq("clasificacion"), anyMap())).thenReturn("prompt clasificacion");

        RespuestaIA respuestaIA = new RespuestaIA("json", "openai", "gemini", 50, 20, BigDecimal.ZERO, 100L);
        when(asistenteIA.completar(anyString(), anyString())).thenReturn(respuestaIA);

        ClasificacionIA clasificacion = new ClasificacionIA(
                Categoria.ENVIO,
                PrioridadTicket.ALTA,
                Sentimiento.MOLESTO,
                "Pedido con retraso",
                1045,
                null
        );
        when(lectorJsonIA.leer(eq(respuestaIA), eq(ClasificacionIA.class))).thenReturn(clasificacion);

        TicketRespuesta ticketRespuesta = new TicketRespuesta(
                id, "Laura", "laura@correo.com", CanalTicket.WHATSAPP, ticket.getMensaje(),
                EstadoTicket.ABIERTO, PrioridadTicket.ALTA, Categoria.ENVIO, Sentimiento.MOLESTO,
                "Pedido con retraso", 1045, LocalDateTime.now(), LocalDateTime.now(),
                null, EstadoIA.CLASIFICADO
        );
        when(ticketServicio.aplicarClasificacion(id, clasificacion, 1045, null)).thenReturn(ticketRespuesta);

        ClasificacionRespuesta resultado = clasificacionServicio.clasificar(id);

        assertNotNull(resultado);
        assertEquals(Categoria.ENVIO, resultado.ticket().categoria());
        assertEquals(1045, resultado.ticket().numeroPedido());
        verify(ticketServicio).aplicarClasificacion(id, clasificacion, 1045, null);
    }

    @Test
    @DisplayName("clasificar_numeroPedidoNoApareceEnMensaje_descartaNumeroPedido")
    void clasificar_numeroPedidoNoApareceEnMensaje_descartaNumeroPedido() {
        Long id = 1L;
        Ticket ticket = new Ticket(
                id,
                "Laura",
                "laura@correo.com",
                CanalTicket.WHATSAPP,
                "Mi café llegó frío",
                EstadoTicket.ABIERTO,
                PrioridadTicket.MEDIA,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(ticketRepositorio.findById(id)).thenReturn(Optional.of(ticket));
        when(bibliotecaPrompts.cargar(eq("clasificacion"), anyMap())).thenReturn("prompt clasificacion");

        RespuestaIA respuestaIA = new RespuestaIA("json", "openai", "gemini", 50, 20, BigDecimal.ZERO, 100L);
        when(asistenteIA.completar(anyString(), anyString())).thenReturn(respuestaIA);

        ClasificacionIA clasificacion = new ClasificacionIA(
                Categoria.ENVIO,
                PrioridadTicket.ALTA,
                Sentimiento.MOLESTO,
                "Pedido frio",
                9999,
                null
        );
        when(lectorJsonIA.leer(eq(respuestaIA), eq(ClasificacionIA.class))).thenReturn(clasificacion);

        TicketRespuesta ticketRespuesta = new TicketRespuesta(
                id, "Laura", "laura@correo.com", CanalTicket.WHATSAPP, ticket.getMensaje(),
                EstadoTicket.ABIERTO, PrioridadTicket.ALTA, Categoria.ENVIO, Sentimiento.MOLESTO,
                "Pedido frio", null, LocalDateTime.now(), LocalDateTime.now(),
                null, EstadoIA.CLASIFICADO
        );
        when(ticketServicio.aplicarClasificacion(id, clasificacion, null, null)).thenReturn(ticketRespuesta);

        ClasificacionRespuesta resultado = clasificacionServicio.clasificar(id);

        assertNotNull(resultado);
        assertNull(resultado.ticket().numeroPedido());
        verify(ticketServicio).aplicarClasificacion(id, clasificacion, null, null);
    }

    @Test
    @DisplayName("clasificar_fechaLimiteValida_usaFechaCreacionComoHoyYGuardaFecha")
    void clasificar_fechaLimiteValida_usaFechaCreacionComoHoyYGuardaFecha() {
        Long id = 2L;
        LocalDateTime fechaCreacion = LocalDateTime.of(2026, 5, 10, 9, 30);
        LocalDate fechaEsperada = LocalDate.of(2026, 5, 11);
        Ticket ticket = new Ticket(
                id, "Laura", "laura@correo.com", CanalTicket.WHATSAPP,
                "Lo necesito para mañana, pedido 1045",
                EstadoTicket.ABIERTO, PrioridadTicket.MEDIA, fechaCreacion, fechaCreacion
        );

        when(ticketRepositorio.findById(id)).thenReturn(Optional.of(ticket));
        when(bibliotecaPrompts.cargar("clasificacion", Map.of("hoy", "2026-05-10", "manana", "2026-05-11")))
                .thenReturn("prompt clasificacion");

        RespuestaIA respuestaIA = new RespuestaIA("json", "openai", "gemini", 50, 20, BigDecimal.ZERO, 100L);
        when(asistenteIA.completar(anyString(), anyString())).thenReturn(respuestaIA);

        ClasificacionIA clasificacion = new ClasificacionIA(
                Categoria.ENVIO, PrioridadTicket.URGENTE, Sentimiento.MOLESTO,
                "Necesita pedido mañana", 1045, "2026-05-11"
        );
        when(lectorJsonIA.leer(eq(respuestaIA), eq(ClasificacionIA.class))).thenReturn(clasificacion);

        TicketRespuesta ticketRespuesta = new TicketRespuesta(
                id, "Laura", "laura@correo.com", CanalTicket.WHATSAPP, ticket.getMensaje(),
                EstadoTicket.ABIERTO, PrioridadTicket.URGENTE, Categoria.ENVIO, Sentimiento.MOLESTO,
                "Necesita pedido mañana", 1045, fechaCreacion, fechaCreacion,
                fechaEsperada, EstadoIA.CLASIFICADO
        );
        when(ticketServicio.aplicarClasificacion(id, clasificacion, 1045, fechaEsperada)).thenReturn(ticketRespuesta);

        ClasificacionRespuesta resultado = clasificacionServicio.clasificar(id);

        assertEquals(fechaEsperada, resultado.ticket().fechaLimite());
        verify(ticketServicio).aplicarClasificacion(id, clasificacion, 1045, fechaEsperada);
    }

    @Test
    @DisplayName("clasificar_fechaLimiteFueraDeRango_descartaFecha")
    void clasificar_fechaLimiteFueraDeRango_descartaFecha() {
        Long id = 3L;
        LocalDateTime fechaCreacion = LocalDateTime.of(2026, 5, 10, 9, 30);
        Ticket ticket = new Ticket(
                id, "Pedro", "pedro@correo.com", CanalTicket.CORREO,
                "Lo necesitaba ayer o dentro de 3 meses",
                EstadoTicket.ABIERTO, PrioridadTicket.MEDIA, fechaCreacion, fechaCreacion
        );

        when(ticketRepositorio.findById(id)).thenReturn(Optional.of(ticket));
        when(bibliotecaPrompts.cargar(eq("clasificacion"), anyMap())).thenReturn("prompt");

        RespuestaIA respuestaIA = new RespuestaIA("json", "openai", "gemini", 50, 20, BigDecimal.ZERO, 100L);
        when(asistenteIA.completar(anyString(), anyString())).thenReturn(respuestaIA);

        ClasificacionIA clasificacion = new ClasificacionIA(
                Categoria.CONSULTA, PrioridadTicket.BAJA, Sentimiento.NEUTRAL,
                "Consulta general", null, "2026-08-01"
        );
        when(lectorJsonIA.leer(eq(respuestaIA), eq(ClasificacionIA.class))).thenReturn(clasificacion);

        TicketRespuesta ticketRespuesta = new TicketRespuesta(
                id, "Pedro", "pedro@correo.com", CanalTicket.CORREO, ticket.getMensaje(),
                EstadoTicket.ABIERTO, PrioridadTicket.BAJA, Categoria.CONSULTA, Sentimiento.NEUTRAL,
                "Consulta general", null, fechaCreacion, fechaCreacion,
                null, EstadoIA.CLASIFICADO
        );
        when(ticketServicio.aplicarClasificacion(id, clasificacion, null, null)).thenReturn(ticketRespuesta);

        ClasificacionRespuesta resultado = clasificacionServicio.clasificar(id);

        assertNull(resultado.ticket().fechaLimite());
        verify(ticketServicio).aplicarClasificacion(id, clasificacion, null, null);
    }
}

