package com.JeanEsguerra.atiende.ticket.servicio;

import com.JeanEsguerra.atiende.ia.AsistenteIA;
import com.JeanEsguerra.atiende.ia.BibliotecaPrompts;
import com.JeanEsguerra.atiende.ia.LectorJsonIA;
import com.JeanEsguerra.atiende.ia.dto.FacturaIA;
import com.JeanEsguerra.atiende.ia.dto.RespuestaIA;
import com.JeanEsguerra.atiende.ia.excepcion.RespuestaIaInvalidaException;
import com.JeanEsguerra.atiende.pedido.servicio.PedidoService;
import com.JeanEsguerra.atiende.ticket.dto.BorradorIA;
import com.JeanEsguerra.atiende.ticket.dto.BorradorRespuesta;
import com.JeanEsguerra.atiende.ticket.excepcion.TicketNoEncontradoException;
import com.JeanEsguerra.atiende.ticket.modelo.CanalTicket;
import com.JeanEsguerra.atiende.ticket.modelo.Ticket;
import com.JeanEsguerra.atiende.ticket.repositorio.TicketRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class BorradorService {

    private final TicketRepositorio ticketRepositorio;
    private final PedidoService pedidoService;
    private final AsistenteIA asistenteIA;
    private final BibliotecaPrompts bibliotecaPrompts;
    private final LectorJsonIA lectorJsonIA;

    public BorradorService(
            TicketRepositorio ticketRepositorio,
            PedidoService pedidoService,
            AsistenteIA asistenteIA,
            BibliotecaPrompts bibliotecaPrompts,
            LectorJsonIA lectorJsonIA
    ) {
        this.ticketRepositorio = ticketRepositorio;
        this.pedidoService = pedidoService;
        this.asistenteIA = asistenteIA;
        this.bibliotecaPrompts = bibliotecaPrompts;
        this.lectorJsonIA = lectorJsonIA;
    }

    @Transactional(readOnly = true)
    public BorradorRespuesta generarBorrador(Long id) {
        Ticket ticket = ticketRepositorio.findById(id)
                .orElseThrow(() -> new TicketNoEncontradoException(id));

        Integer numeroPedido = ticket.getNumeroPedido();
        if (numeroPedido == null) {
            numeroPedido = extraerNumeroPedidoDelMensaje(ticket.getMensaje());
        }

        String datosVerificados = numeroPedido != null ? pedidoService.datosVerificados(numeroPedido) : "";
        if (datosVerificados == null || datosVerificados.isBlank()) {
            datosVerificados = "No hay datos verificados para este pedido.";
        }

        String formato = ticket.getCanal() == CanalTicket.CORREO ? "correo" : "mensaje corto (WhatsApp o chat)";

        Map<String, String> variables = Map.of(
                "cliente", ticket.getClienteNombre(),
                "formato", formato,
                "datos", datosVerificados
        );

        String instrucciones = bibliotecaPrompts.cargar("borrador-respuesta", variables);
        RespuestaIA respuestaIA = asistenteIA.completar(instrucciones, ticket.getMensaje());

        BorradorIA borradorIA = lectorJsonIA.leer(respuestaIA, BorradorIA.class);
        if (borradorIA == null || borradorIA.cuerpo() == null || borradorIA.cuerpo().isBlank()) {
            throw new RespuestaIaInvalidaException("El borrador devuelto por la IA no contiene cuerpo");
        }

        String asunto = ticket.getCanal() == CanalTicket.CORREO ? borradorIA.asunto() : null;

        return new BorradorRespuesta(asunto, borradorIA.cuerpo(), FacturaIA.de(respuestaIA));
    }

    private Integer extraerNumeroPedidoDelMensaje(String mensaje) {
        if (mensaje == null) {
            return null;
        }
        Pattern pattern = Pattern.compile("\\b(\\d{4,5})\\b");
        Matcher matcher = pattern.matcher(mensaje);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException ignored) {
            }
        }
        return null;
    }
}

