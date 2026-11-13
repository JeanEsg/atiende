package com.JeanEsguerra.atiende.ticket.servicio;

import com.JeanEsguerra.atiende.ia.AsistenteIA;
import com.JeanEsguerra.atiende.ia.BibliotecaPrompts;
import com.JeanEsguerra.atiende.ia.LectorJsonIA;
import com.JeanEsguerra.atiende.ia.dto.RespuestaIA;
import com.JeanEsguerra.atiende.pedido.servicio.PedidoService;
import com.JeanEsguerra.atiende.ticket.dto.BorradorIA;
import com.JeanEsguerra.atiende.ticket.dto.BorradorRespuesta;
import com.JeanEsguerra.atiende.ticket.modelo.CanalTicket;
import com.JeanEsguerra.atiende.ticket.modelo.EstadoTicket;
import com.JeanEsguerra.atiende.ticket.modelo.PrioridadTicket;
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
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BorradorServiceTest {

    @Mock
    private TicketRepositorio ticketRepositorio;

    @Mock
    private PedidoService pedidoService;

    @Mock
    private AsistenteIA asistenteIA;

    @Mock
    private BibliotecaPrompts bibliotecaPrompts;

    @Mock
    private LectorJsonIA lectorJsonIA;

    private BorradorService borradorService;

    @BeforeEach
    void setUp() {
        borradorService = new BorradorService(
                ticketRepositorio,
                pedidoService,
                asistenteIA,
                bibliotecaPrompts,
                lectorJsonIA
        );
    }

    @Test
    @DisplayName("generarBorrador_canalWhatsapp_noIncluyeAsunto")
    void generarBorrador_canalWhatsapp_noIncluyeAsunto() {
        Long id = 1L;
        Ticket ticket = new Ticket(
                id, "Laura", "laura@correo.com", CanalTicket.WHATSAPP,
                "Mi café del pedido 1045 no llega",
                EstadoTicket.ABIERTO, PrioridadTicket.MEDIA, LocalDateTime.now(), LocalDateTime.now()
        );
        ticket.setNumeroPedido(1045);

        when(ticketRepositorio.findById(id)).thenReturn(Optional.of(ticket));
        when(pedidoService.datosVerificados(1045)).thenReturn("TransAndina TA-778201 3 días de retraso");
        when(bibliotecaPrompts.cargar(eq("borrador-respuesta"), anyMap())).thenReturn("prompt");

        RespuestaIA respuestaIA = new RespuestaIA("json", "openai", "gemini", 100, 50, BigDecimal.ZERO, 200L);
        when(asistenteIA.completar(anyString(), anyString())).thenReturn(respuestaIA);

        BorradorIA borradorIA = new BorradorIA("Asunto innecesario", "Hola Laura, lamentamos el retraso de 3 días con TransAndina...");
        when(lectorJsonIA.leer(eq(respuestaIA), eq(BorradorIA.class))).thenReturn(borradorIA);

        BorradorRespuesta resultado = borradorService.generarBorrador(id);

        assertNotNull(resultado);
        assertNull(resultado.asunto());
        assertEquals("Hola Laura, lamentamos el retraso de 3 días con TransAndina...", resultado.cuerpo());
    }

    @Test
    @DisplayName("generarBorrador_canalCorreo_incluyeAsunto")
    void generarBorrador_canalCorreo_incluyeAsunto() {
        Long id = 2L;
        Ticket ticket = new Ticket(
                id, "Carlos", "carlos@correo.com", CanalTicket.CORREO,
                "Mi pedido 1045 tiene demora",
                EstadoTicket.ABIERTO, PrioridadTicket.MEDIA, LocalDateTime.now(), LocalDateTime.now()
        );
        ticket.setNumeroPedido(1045);

        when(ticketRepositorio.findById(id)).thenReturn(Optional.of(ticket));
        when(pedidoService.datosVerificados(1045)).thenReturn("TransAndina TA-778201 3 días de retraso");
        when(bibliotecaPrompts.cargar(eq("borrador-respuesta"), anyMap())).thenReturn("prompt");

        RespuestaIA respuestaIA = new RespuestaIA("json", "openai", "gemini", 100, 50, BigDecimal.ZERO, 200L);
        when(asistenteIA.completar(anyString(), anyString())).thenReturn(respuestaIA);

        BorradorIA borradorIA = new BorradorIA("Actualización sobre su pedido 1045", "Estimado Carlos...");
        when(lectorJsonIA.leer(eq(respuestaIA), eq(BorradorIA.class))).thenReturn(borradorIA);

        BorradorRespuesta resultado = borradorService.generarBorrador(id);

        assertNotNull(resultado);
        assertEquals("Actualización sobre su pedido 1045", resultado.asunto());
        assertEquals("Estimado Carlos...", resultado.cuerpo());
    }
}

