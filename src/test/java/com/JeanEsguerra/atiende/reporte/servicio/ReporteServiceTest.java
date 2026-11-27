package com.JeanEsguerra.atiende.reporte.servicio;

import com.JeanEsguerra.atiende.ia.AsistenteIA;
import com.JeanEsguerra.atiende.ia.BibliotecaPrompts;
import com.JeanEsguerra.atiende.ia.dto.RespuestaIA;
import com.JeanEsguerra.atiende.reporte.dto.CifrasSemana;
import com.JeanEsguerra.atiende.reporte.dto.ReporteSemanalResponse;
import com.JeanEsguerra.atiende.ticket.dto.TicketRespuesta;
import com.JeanEsguerra.atiende.ticket.modelo.CanalTicket;
import com.JeanEsguerra.atiende.ticket.modelo.Categoria;
import com.JeanEsguerra.atiende.ticket.modelo.EstadoIA;
import com.JeanEsguerra.atiende.ticket.modelo.EstadoTicket;
import com.JeanEsguerra.atiende.ticket.modelo.PrioridadTicket;
import com.JeanEsguerra.atiende.ticket.modelo.Sentimiento;
import com.JeanEsguerra.atiende.ticket.servicio.TicketServicio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock
    private TicketServicio ticketServicio;

    @Mock
    private AsistenteIA asistenteIA;

    @Mock
    private BibliotecaPrompts bibliotecaPrompts;

    private ReporteService reporteService;

    @BeforeEach
    void setUp() {
        reporteService = new ReporteService(ticketServicio, asistenteIA, bibliotecaPrompts);
    }

    @Test
    @DisplayName("calcularCifras_agrupaOrdenadoConSinClasificarYCuentaChatbotYSinClasificar")
    void calcularCifras_agrupaOrdenadoConSinClasificarYCuentaChatbotYSinClasificar() {
        LocalDateTime ahora = LocalDateTime.now();
        TicketRespuesta t1 = new TicketRespuesta(
                1L, "Laura", "laura@correo.com", CanalTicket.WHATSAPP, "Mensaje privado de Laura",
                EstadoTicket.ABIERTO, PrioridadTicket.URGENTE, Categoria.ENVIO, Sentimiento.MOLESTO,
                "Retraso", 1045, ahora, ahora, null, EstadoIA.CLASIFICADO
        );
        TicketRespuesta t2 = new TicketRespuesta(
                2L, "Carlos", "carlos@correo.com", CanalTicket.CHAT_WEB, "Mensaje privado de Carlos",
                EstadoTicket.ABIERTO, PrioridadTicket.MEDIA, null, null,
                null, null, ahora, ahora, null, EstadoIA.PENDIENTE
        );
        TicketRespuesta t3 = new TicketRespuesta(
                3L, "Ana", "ana@correo.com", CanalTicket.CHAT_WEB, "Mensaje privado de Ana",
                EstadoTicket.EN_PROCESO, PrioridadTicket.BAJA, Categoria.CONSULTA, Sentimiento.NEUTRAL,
                "Consulta", null, ahora, ahora, null, EstadoIA.FALLIDO
        );

        CifrasSemana cifras = reporteService.calcularCifras(List.of(t1, t2, t3));

        assertEquals(3, cifras.total());
        assertEquals(List.of("CONSULTA", "ENVIO", "SIN_CLASIFICAR"), List.copyOf(cifras.porCategoria().keySet()));
        assertEquals(1L, cifras.porCategoria().get("SIN_CLASIFICAR"));
        assertEquals(List.of("BAJA", "MEDIA", "URGENTE"), List.copyOf(cifras.porPrioridad().keySet()));
        assertEquals(List.of("MOLESTO", "NEUTRAL", "SIN_CLASIFICAR"), List.copyOf(cifras.porSentimiento().keySet()));
        assertEquals(2L, cifras.escaladosPorChatbot());
        assertEquals(2L, cifras.sinClasificar());

        String texto = cifras.comoTexto();
        assertTrue(texto.contains("Total de tickets: 3"));
        assertTrue(texto.contains("SIN_CLASIFICAR=1"));
        assertTrue(texto.contains("Escalados por chatbot (CHAT_WEB): 2"));
        assertTrue(texto.contains("Sin clasificar (no CLASIFICADO): 2"));
    }

    @Test
    @DisplayName("generarSemanal_enviaSoloCifrasSinMensajesDeClientes")
    void generarSemanal_enviaSoloCifrasSinMensajesDeClientes() {
        LocalDateTime ahora = LocalDateTime.now();
        String mensajeSecretoCliente = "Mi teléfono es 3001234567 y mi pedido 1045 no llega";
        TicketRespuesta ticket = new TicketRespuesta(
                1L, "Laura", "laura@correo.com", CanalTicket.WHATSAPP, mensajeSecretoCliente,
                EstadoTicket.ABIERTO, PrioridadTicket.URGENTE, Categoria.ENVIO, Sentimiento.MOLESTO,
                "Retraso", 1045, ahora, ahora, null, EstadoIA.CLASIFICADO
        );

        when(ticketServicio.creadosDesde(any(LocalDateTime.class))).thenReturn(List.of(ticket));
        when(bibliotecaPrompts.cargar("reporte-semanal")).thenReturn("prompt reporte");
        when(asistenteIA.completar(anyString(), anyString())).thenReturn(
                new RespuestaIA("Esta semana hubo 1 caso urgente y 1 cliente molesto.", "openai", "gemini", 80, 20, BigDecimal.ZERO, 150L)
        );

        ReporteSemanalResponse respuesta = reporteService.generarSemanal();

        assertNotNull(respuesta);
        assertEquals(1, respuesta.cifras().total());
        assertEquals("Esta semana hubo 1 caso urgente y 1 cliente molesto.", respuesta.resumenEjecutivo());
        assertNotNull(respuesta.factura());

        ArgumentCaptor<String> captorMensaje = ArgumentCaptor.forClass(String.class);
        verify(asistenteIA).completar(anyString(), captorMensaje.capture());
        assertFalse(captorMensaje.getValue().contains(mensajeSecretoCliente));
        assertTrue(captorMensaje.getValue().contains("Total de tickets: 1"));
    }
}

