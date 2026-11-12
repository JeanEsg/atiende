package com.JeanEsguerra.atiende.ticket.servicio;

import com.JeanEsguerra.atiende.ia.AsistenteIA;
import com.JeanEsguerra.atiende.ia.dto.RespuestaIA;
import com.JeanEsguerra.atiende.ticket.dto.AnalisisSentimientoRespuesta;
import com.JeanEsguerra.atiende.ticket.excepcion.TicketNoEncontradoException;
import com.JeanEsguerra.atiende.ticket.modelo.Sentimiento;
import com.JeanEsguerra.atiende.ticket.modelo.Ticket;
import com.JeanEsguerra.atiende.ticket.repositorio.TicketRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SentimientoServicio {

    private static final String INSTRUCCIONES_SENTIMIENTO =
            "Eres un asistente de atención al cliente de Grano Alto Café. " +
            "Analiza el sentimiento del mensaje del cliente y responde ÚNICAMENTE con una de estas tres palabras: " +
            "MOLESTO, NEUTRAL o CONTENTO. No incluyas explicaciones ni texto adicional.";

    private final TicketRepositorio ticketRepositorio;
    private final AsistenteIA asistenteIA;

    public SentimientoServicio(TicketRepositorio ticketRepositorio, AsistenteIA asistenteIA) {
        this.ticketRepositorio = ticketRepositorio;
        this.asistenteIA = asistenteIA;
    }

    @Transactional(readOnly = true)
    public AnalisisSentimientoRespuesta analizarSentimiento(Long id) {
        Ticket ticket = ticketRepositorio.findById(id)
                .orElseThrow(() -> new TicketNoEncontradoException(id));

        RespuestaIA respuestaIA = asistenteIA.completar(INSTRUCCIONES_SENTIMIENTO, ticket.getMensaje());
        Sentimiento sentimiento = Sentimiento.desdeTexto(respuestaIA.texto());

        return new AnalisisSentimientoRespuesta(
                sentimiento,
                respuestaIA.proveedor(),
                respuestaIA.modelo(),
                respuestaIA.tokensEntrada(),
                respuestaIA.tokensSalida(),
                respuestaIA.costoEstimado(),
                respuestaIA.milisegundos()
        );
    }
}

