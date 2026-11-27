package com.JeanEsguerra.atiende.ticket.servicio;

import com.JeanEsguerra.atiende.pedido.servicio.PedidoService;
import com.JeanEsguerra.atiende.ticket.dto.TicketEnFilaResponse;
import com.JeanEsguerra.atiende.ticket.dto.TicketRespuesta;
import com.JeanEsguerra.atiende.ticket.modelo.CanalTicket;
import com.JeanEsguerra.atiende.ticket.modelo.Categoria;
import com.JeanEsguerra.atiende.ticket.modelo.EstadoIA;
import com.JeanEsguerra.atiende.ticket.modelo.EstadoTicket;
import com.JeanEsguerra.atiende.ticket.modelo.PrioridadTicket;
import com.JeanEsguerra.atiende.ticket.modelo.Sentimiento;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FilaServiceTest {

    @Mock
    private TicketServicio ticketServicio;

    @Mock
    private PedidoService pedidoService;

    private FilaService filaService;

    @BeforeEach
    void setUp() {
        filaService = new FilaService(ticketServicio, pedidoService, new CalculadoraUrgencia());
    }

    @Test
    @DisplayName("obtenerFila_ordenaDeMayorAMenorPuntajeYPoneALauraDePrimera")
    void obtenerFila_ordenaDeMayorAMenorPuntajeYPoneALauraDePrimera() {
        LocalDateTime ahora = LocalDateTime.now();
        TicketRespuesta consulta = new TicketRespuesta(
                1L, "Carlos", "carlos@correo.com", CanalTicket.CHAT_WEB, "Consulta",
                EstadoTicket.ABIERTO, PrioridadTicket.BAJA, Categoria.CONSULTA, Sentimiento.NEUTRAL,
                "Consulta", null, ahora, ahora, null, EstadoIA.CLASIFICADO
        );
        TicketRespuesta laura = new TicketRespuesta(
                2L, "Laura", "laura@correo.com", CanalTicket.WHATSAPP, "Urgente pedido 1045",
                EstadoTicket.EN_PROCESO, PrioridadTicket.URGENTE, Categoria.ENVIO, Sentimiento.MOLESTO,
                "Retraso regalo", 1045, ahora, ahora, LocalDate.now().plusDays(1), EstadoIA.CLASIFICADO
        );

        when(ticketServicio.listarPorAtender()).thenReturn(List.of(consulta, laura));
        when(pedidoService.diasDeRetraso((Integer) null)).thenReturn(0);
        when(pedidoService.diasDeRetraso(1045)).thenReturn(3);

        List<TicketEnFilaResponse> fila = filaService.obtenerFila();

        assertEquals(2, fila.size());
        assertEquals("Laura", fila.get(0).ticket().clienteNombre());
        assertEquals(95, fila.get(0).puntaje());
        assertEquals(4, fila.get(0).razones().size());
        assertEquals("Carlos", fila.get(1).ticket().clienteNombre());
        assertEquals(5, fila.get(1).puntaje());
    }
}

