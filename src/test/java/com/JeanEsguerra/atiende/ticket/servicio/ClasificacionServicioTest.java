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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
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
        when(bibliotecaPrompts.cargar("clasificacion")).thenReturn("prompt clasificacion");

        RespuestaIA respuestaIA = new RespuestaIA("json", "openai", "gemini", 50, 20, BigDecimal.ZERO, 100L);
        when(asistenteIA.completar(anyString(), anyString())).thenReturn(respuestaIA);

        ClasificacionIA clasificacion = new ClasificacionIA(
                Categoria.ENVIO,
                PrioridadTicket.ALTA,
                Sentimiento.MOLESTO,
                "Pedido con retraso",
                1045
        );
        when(lectorJsonIA.leer(eq(respuestaIA), eq(ClasificacionIA.class))).thenReturn(clasificacion);

        TicketRespuesta ticketRespuesta = new TicketRespuesta(
                id, "Laura", "laura@correo.com", CanalTicket.WHATSAPP, ticket.getMensaje(),
                EstadoTicket.ABIERTO, PrioridadTicket.ALTA, Categoria.ENVIO, Sentimiento.MOLESTO,
                "Pedido con retraso", 1045, LocalDateTime.now(), LocalDateTime.now()
        );
        when(ticketServicio.aplicarClasificacion(id, clasificacion, 1045)).thenReturn(ticketRespuesta);

        ClasificacionRespuesta resultado = clasificacionServicio.clasificar(id);

        assertNotNull(resultado);
        assertEquals(Categoria.ENVIO, resultado.ticket().categoria());
        assertEquals(1045, resultado.ticket().numeroPedido());
        verify(ticketServicio).aplicarClasificacion(id, clasificacion, 1045);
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
        when(bibliotecaPrompts.cargar("clasificacion")).thenReturn("prompt clasificacion");

        RespuestaIA respuestaIA = new RespuestaIA("json", "openai", "gemini", 50, 20, BigDecimal.ZERO, 100L);
        when(asistenteIA.completar(anyString(), anyString())).thenReturn(respuestaIA);

        ClasificacionIA clasificacion = new ClasificacionIA(
                Categoria.ENVIO,
                PrioridadTicket.ALTA,
                Sentimiento.MOLESTO,
                "Pedido frio",
                9999
        );
        when(lectorJsonIA.leer(eq(respuestaIA), eq(ClasificacionIA.class))).thenReturn(clasificacion);

        TicketRespuesta ticketRespuesta = new TicketRespuesta(
                id, "Laura", "laura@correo.com", CanalTicket.WHATSAPP, ticket.getMensaje(),
                EstadoTicket.ABIERTO, PrioridadTicket.ALTA, Categoria.ENVIO, Sentimiento.MOLESTO,
                "Pedido frio", null, LocalDateTime.now(), LocalDateTime.now()
        );
        when(ticketServicio.aplicarClasificacion(id, clasificacion, null)).thenReturn(ticketRespuesta);

        ClasificacionRespuesta resultado = clasificacionServicio.clasificar(id);

        assertNotNull(resultado);
        assertNull(resultado.ticket().numeroPedido());
        verify(ticketServicio).aplicarClasificacion(id, clasificacion, null);
    }
}

