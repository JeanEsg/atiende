package com.JeanEsguerra.atiende.chat.servicio;

import com.JeanEsguerra.atiende.chat.dto.ChatRequest;
import com.JeanEsguerra.atiende.chat.dto.ChatResponse;
import com.JeanEsguerra.atiende.chat.dto.RolTurno;
import com.JeanEsguerra.atiende.chat.dto.TurnoChat;
import com.JeanEsguerra.atiende.ia.AsistenteIA;
import com.JeanEsguerra.atiende.ia.BibliotecaPrompts;
import com.JeanEsguerra.atiende.ia.LectorJsonIA;
import com.JeanEsguerra.atiende.ia.dto.FacturaIA;
import com.JeanEsguerra.atiende.ia.dto.RespuestaIA;
import com.JeanEsguerra.atiende.ia.excepcion.RespuestaIaInvalidaException;
import com.JeanEsguerra.atiende.pedido.servicio.PedidoService;
import com.JeanEsguerra.atiende.ticket.dto.CrearTicketRequest;
import com.JeanEsguerra.atiende.ticket.dto.TicketRespuesta;
import com.JeanEsguerra.atiende.ticket.modelo.CanalTicket;
import com.JeanEsguerra.atiende.ticket.servicio.TicketServicio;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ChatbotService {

    record RespuestaChatbotIA(String respuesta, boolean escalar) {
    }

    private static final int MAXIMO_MENSAJE_TICKET = 2000;
    private static final List<String> PROMESAS_PROHIBIDAS = List.of("cupón", "cupon", "descuento", "reembols");
    private static final String RESPUESTA_SEGURA =
            "Una persona de nuestro equipo revisará su solicitud y lo contactará pronto.";

    private final PedidoService pedidoService;
    private final TicketServicio ticketServicio;
    private final AsistenteIA asistenteIA;
    private final BibliotecaPrompts bibliotecaPrompts;
    private final LectorJsonIA lectorJsonIA;

    public ChatbotService(PedidoService pedidoService, TicketServicio ticketServicio,
                          AsistenteIA asistenteIA, BibliotecaPrompts bibliotecaPrompts,
                          LectorJsonIA lectorJsonIA) {
        this.pedidoService = pedidoService;
        this.ticketServicio = ticketServicio;
        this.asistenteIA = asistenteIA;
        this.bibliotecaPrompts = bibliotecaPrompts;
        this.lectorJsonIA = lectorJsonIA;
    }

    public ChatResponse responder(ChatRequest request) {
        String datos = pedidoService.datosVerificados(request.numeroPedido());
        String instrucciones = bibliotecaPrompts.cargar("chatbot", Map.of(
                "cliente", request.clienteNombre(),
                "datos", datos != null ? datos : ""));
        RespuestaIA respuesta = asistenteIA.completar(instrucciones, comoConversacion(request.historial()));

        RespuestaChatbotIA chatbot = lectorJsonIA.leer(respuesta, RespuestaChatbotIA.class);
        if (chatbot.respuesta() == null || chatbot.respuesta().isBlank()) {
            throw new RespuestaIaInvalidaException("La respuesta del chatbot devuelta por la IA está vacía");
        }

        if (prometeAlgoNoPermitido(chatbot.respuesta())) {
            return new ChatResponse(RESPUESTA_SEGURA, true, escalarATicket(request), FacturaIA.de(respuesta));
        }
        Long ticketId = chatbot.escalar() ? escalarATicket(request) : null;
        return new ChatResponse(chatbot.respuesta(), chatbot.escalar(), ticketId, FacturaIA.de(respuesta));
    }

    public ChatResponse conversar(ChatRequest request) {
        return responder(request);
    }

    private boolean prometeAlgoNoPermitido(String respuesta) {
        String texto = respuesta.toLowerCase(Locale.ROOT);
        return PROMESAS_PROHIBIDAS.stream().anyMatch(texto::contains);
    }

    private String comoConversacion(List<TurnoChat> historial) {
        return historial.stream()
                .map(turno -> (turno.rol() == RolTurno.CLIENTE ? "Cliente: " : "Grano: ") + turno.texto())
                .collect(Collectors.joining("\n"));
    }

    private Long escalarATicket(ChatRequest request) {
        String mensajesDelCliente = request.historial().stream()
                .filter(turno -> turno.rol() == RolTurno.CLIENTE)
                .map(TurnoChat::texto)
                .collect(Collectors.joining(" | "));
        if (mensajesDelCliente.length() > MAXIMO_MENSAJE_TICKET) {
            mensajesDelCliente = mensajesDelCliente.substring(0, MAXIMO_MENSAJE_TICKET);
        }
        TicketRespuesta ticket = ticketServicio.crear(new CrearTicketRequest(
                request.clienteNombre(), request.clienteContacto(), CanalTicket.CHAT_WEB, mensajesDelCliente));
        return ticket.id();
    }
}
