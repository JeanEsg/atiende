package com.JeanEsguerra.atiende.chat.servicio;

import com.JeanEsguerra.atiende.chat.dto.ChatRequest;
import com.JeanEsguerra.atiende.chat.dto.ChatResponse;
import com.JeanEsguerra.atiende.chat.dto.ChatbotIA;
import com.JeanEsguerra.atiende.chat.dto.RolTurno;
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

import java.text.Normalizer;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class ChatbotService {

    private static final String MENSAJE_SEGURO_PROMESA =
            "Para gestionar solicitudes sobre descuentos, cupones o reembolsos, he comunicado tu caso a un asesor de nuestro equipo humano que te contactará pronto.";

    private static final Pattern PATRON_PROMESAS = Pattern.compile(
            "\\b(cupon|cupones|descuento|descuentos|reembolso|reembolsos)\\b",
            Pattern.CASE_INSENSITIVE
    );

    private final PedidoService pedidoService;
    private final TicketServicio ticketServicio;
    private final AsistenteIA asistenteIA;
    private final BibliotecaPrompts bibliotecaPrompts;
    private final LectorJsonIA lectorJsonIA;

    public ChatbotService(
            PedidoService pedidoService,
            TicketServicio ticketServicio,
            AsistenteIA asistenteIA,
            BibliotecaPrompts bibliotecaPrompts,
            LectorJsonIA lectorJsonIA
    ) {
        this.pedidoService = pedidoService;
        this.ticketServicio = ticketServicio;
        this.asistenteIA = asistenteIA;
        this.bibliotecaPrompts = bibliotecaPrompts;
        this.lectorJsonIA = lectorJsonIA;
    }

    public ChatResponse conversar(ChatRequest request) {
        String datosVerificados = request.numeroPedido() != null
                ? pedidoService.datosVerificados(request.numeroPedido())
                : "";

        if (datosVerificados == null || datosVerificados.isBlank()) {
            datosVerificados = "No hay datos verificados para este pedido.";
        }

        Map<String, String> variables = Map.of(
                "cliente", request.clienteNombre(),
                "datos", datosVerificados
        );

        String instrucciones = bibliotecaPrompts.cargar("chatbot", variables);

        String conversacion = request.historial().stream()
                .map(t -> (t.rol() == RolTurno.CLIENTE ? "Cliente: " : "Grano: ") + t.texto().trim())
                .collect(Collectors.joining("\n"));

        RespuestaIA respuestaIA = asistenteIA.completar(instrucciones, conversacion);

        ChatbotIA chatbotIA = lectorJsonIA.leer(respuestaIA, ChatbotIA.class);
        if (chatbotIA == null || chatbotIA.respuesta() == null || chatbotIA.respuesta().isBlank() || chatbotIA.escalar() == null) {
            throw new RespuestaIaInvalidaException("La respuesta del chatbot devuelta por la IA no es válida");
        }

        String textoRespuesta = chatbotIA.respuesta().trim();
        boolean debeEscalar = Boolean.TRUE.equals(chatbotIA.escalar());

        if (prometeBeneficioNoPermitido(textoRespuesta)) {
            textoRespuesta = MENSAJE_SEGURO_PROMESA;
            debeEscalar = true;
        }

        Long ticketId = null;
        if (debeEscalar) {
            String mensajesCliente = request.historial().stream()
                    .filter(t -> t.rol() == RolTurno.CLIENTE)
                    .map(t -> t.texto().trim())
                    .collect(Collectors.joining("\n"));

            if (mensajesCliente.isBlank()) {
                mensajesCliente = "Solicitud de atención humana desde el chat web.";
            }

            if (mensajesCliente.length() > 2000) {
                mensajesCliente = mensajesCliente.substring(0, 2000);
            }

            CrearTicketRequest ticketRequest = new CrearTicketRequest(
                    request.clienteNombre(),
                    request.clienteContacto(),
                    CanalTicket.CHAT_WEB,
                    mensajesCliente
            );

            TicketRespuesta ticketCreado = ticketServicio.crear(ticketRequest);
            ticketId = ticketCreado.id();
        }

        return new ChatResponse(
                textoRespuesta,
                debeEscalar,
                ticketId,
                FacturaIA.de(respuestaIA)
        );
    }

    private boolean prometeBeneficioNoPermitido(String texto) {
        if (texto == null) {
            return false;
        }
        String textoNormalizado = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return PATRON_PROMESAS.matcher(textoNormalizado).find();
    }
}

