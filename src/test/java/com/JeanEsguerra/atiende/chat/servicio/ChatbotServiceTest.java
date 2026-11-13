package com.JeanEsguerra.atiende.chat.servicio;

import com.JeanEsguerra.atiende.chat.dto.ChatRequest;
import com.JeanEsguerra.atiende.chat.dto.ChatResponse;
import com.JeanEsguerra.atiende.chat.dto.ChatbotIA;
import com.JeanEsguerra.atiende.chat.dto.RolTurno;
import com.JeanEsguerra.atiende.chat.dto.TurnoChat;
import com.JeanEsguerra.atiende.ia.AsistenteIA;
import com.JeanEsguerra.atiende.ia.BibliotecaPrompts;
import com.JeanEsguerra.atiende.ia.LectorJsonIA;
import com.JeanEsguerra.atiende.ia.dto.RespuestaIA;
import com.JeanEsguerra.atiende.pedido.servicio.PedidoService;
import com.JeanEsguerra.atiende.ticket.dto.CrearTicketRequest;
import com.JeanEsguerra.atiende.ticket.dto.TicketRespuesta;
import com.JeanEsguerra.atiende.ticket.modelo.CanalTicket;
import com.JeanEsguerra.atiende.ticket.modelo.EstadoTicket;
import com.JeanEsguerra.atiende.ticket.modelo.PrioridadTicket;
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
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatbotServiceTest {

    @Mock
    private PedidoService pedidoService;

    @Mock
    private TicketServicio ticketServicio;

    @Mock
    private AsistenteIA asistenteIA;

    @Mock
    private BibliotecaPrompts bibliotecaPrompts;

    @Mock
    private LectorJsonIA lectorJsonIA;

    private ChatbotService chatbotService;

    @BeforeEach
    void setUp() {
        chatbotService = new ChatbotService(
                pedidoService,
                ticketServicio,
                asistenteIA,
                bibliotecaPrompts,
                lectorJsonIA
        );
    }

    @Test
    @DisplayName("conversar_preguntaFrecuente_respondeSinEscalarNiCrearTicket")
    void conversar_preguntaFrecuente_respondeSinEscalarNiCrearTicket() {
        ChatRequest request = new ChatRequest(
                "Carlos",
                "carlos@correo.com",
                null,
                List.of(new TurnoChat(RolTurno.CLIENTE, "¿Qué tipos de molienda tienen?"))
        );

        when(bibliotecaPrompts.cargar(eq("chatbot"), anyMap())).thenReturn("prompt chatbot");

        RespuestaIA respuestaIA = new RespuestaIA("json", "openai", "gemini", 50, 20, BigDecimal.ZERO, 100L);
        when(asistenteIA.completar(anyString(), anyString())).thenReturn(respuestaIA);

        ChatbotIA chatbotIA = new ChatbotIA("Tenemos molienda fina, media y gruesa.", false);
        when(lectorJsonIA.leer(eq(respuestaIA), eq(ChatbotIA.class))).thenReturn(chatbotIA);

        ChatResponse response = chatbotService.conversar(request);

        assertNotNull(response);
        assertEquals("Tenemos molienda fina, media y gruesa.", response.respuesta());
        assertFalse(response.escalado());
        assertNull(response.ticketId());
        verify(ticketServicio, never()).crear(any(CrearTicketRequest.class));
    }

    @Test
    @DisplayName("conversar_clientePideHablarConPersona_escalaYRetornaTicketId")
    void conversar_clientePideHablarConPersona_escalaYRetornaTicketId() {
        ChatRequest request = new ChatRequest(
                "Laura",
                "laura@correo.com",
                1045L,
                List.of(
                        new TurnoChat(RolTurno.CLIENTE, "Quiero hablar con una persona de soporte.")
                )
        );

        when(pedidoService.datosVerificados(1045L)).thenReturn("TransAndina TA-778201 3 días de retraso");
        when(bibliotecaPrompts.cargar(eq("chatbot"), anyMap())).thenReturn("prompt chatbot");

        RespuestaIA respuestaIA = new RespuestaIA("json", "openai", "gemini", 80, 25, BigDecimal.ZERO, 150L);
        when(asistenteIA.completar(anyString(), anyString())).thenReturn(respuestaIA);

        ChatbotIA chatbotIA = new ChatbotIA("Entiendo, una persona de nuestro equipo te contactará pronto.", true);
        when(lectorJsonIA.leer(eq(respuestaIA), eq(ChatbotIA.class))).thenReturn(chatbotIA);

        TicketRespuesta ticketRespuesta = new TicketRespuesta(
                77L, "Laura", "laura@correo.com", CanalTicket.CHAT_WEB,
                "Quiero hablar con una persona de soporte.", EstadoTicket.ABIERTO, PrioridadTicket.MEDIA,
                LocalDateTime.now(), LocalDateTime.now()
        );
        when(ticketServicio.crear(any(CrearTicketRequest.class))).thenReturn(ticketRespuesta);

        ChatResponse response = chatbotService.conversar(request);

        assertNotNull(response);
        assertTrue(response.escalado());
        assertEquals(77L, response.ticketId());

        ArgumentCaptor<CrearTicketRequest> captor = ArgumentCaptor.forClass(CrearTicketRequest.class);
        verify(ticketServicio).crear(captor.capture());
        assertEquals(CanalTicket.CHAT_WEB, captor.getValue().canal());
        assertEquals("Quiero hablar con una persona de soporte.", captor.getValue().mensaje());
    }

    @Test
    @DisplayName("conversar_promesaNoPermitida_sustituyeMensajeYEscala")
    void conversar_promesaNoPermitida_sustituyeMensajeYEscala() {
        ChatRequest request = new ChatRequest(
                "Pedro",
                "pedro@correo.com",
                null,
                List.of(new TurnoChat(RolTurno.CLIENTE, "Mi pedido tardó mucho, denme una solución."))
        );

        when(bibliotecaPrompts.cargar(eq("chatbot"), anyMap())).thenReturn("prompt chatbot");

        RespuestaIA respuestaIA = new RespuestaIA("json", "openai", "gemini", 70, 30, BigDecimal.ZERO, 120L);
        when(asistenteIA.completar(anyString(), anyString())).thenReturn(respuestaIA);

        // La IA promete un descuento indebidamente y sin escalar
        ChatbotIA chatbotIA = new ChatbotIA("Te regalamos un cupón de descuento del 20% para tu próxima compra.", false);
        when(lectorJsonIA.leer(eq(respuestaIA), eq(ChatbotIA.class))).thenReturn(chatbotIA);

        TicketRespuesta ticketRespuesta = new TicketRespuesta(
                88L, "Pedro", "pedro@correo.com", CanalTicket.CHAT_WEB,
                "Mi pedido tardó mucho, denme una solución.", EstadoTicket.ABIERTO, PrioridadTicket.MEDIA,
                LocalDateTime.now(), LocalDateTime.now()
        );
        when(ticketServicio.crear(any(CrearTicketRequest.class))).thenReturn(ticketRespuesta);

        ChatResponse response = chatbotService.conversar(request);

        assertNotNull(response);
        assertTrue(response.escalado());
        assertEquals(88L, response.ticketId());
        assertTrue(response.respuesta().contains("Para gestionar solicitudes sobre descuentos, cupones o reembolsos"));
        assertFalse(response.respuesta().contains("20%"));
        verify(ticketServicio).crear(any(CrearTicketRequest.class));
    }
}

