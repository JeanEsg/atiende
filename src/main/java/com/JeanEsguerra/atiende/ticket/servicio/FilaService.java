package com.JeanEsguerra.atiende.ticket.servicio;

import com.JeanEsguerra.atiende.pedido.servicio.PedidoService;
import com.JeanEsguerra.atiende.ticket.dto.TicketEnFilaResponse;
import com.JeanEsguerra.atiende.ticket.dto.TicketRespuesta;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class FilaService {

    private final TicketServicio ticketServicio;
    private final PedidoService pedidoService;
    private final CalculadoraUrgencia calculadoraUrgencia;

    public FilaService(
            TicketServicio ticketServicio,
            PedidoService pedidoService,
            CalculadoraUrgencia calculadoraUrgencia
    ) {
        this.ticketServicio = ticketServicio;
        this.pedidoService = pedidoService;
        this.calculadoraUrgencia = calculadoraUrgencia;
    }

    public List<TicketEnFilaResponse> obtenerFila() {
        List<TicketRespuesta> porAtender = ticketServicio.listarPorAtender();

        return porAtender.stream()
                .map(ticket -> {
                    int diasRetraso = pedidoService.diasDeRetraso(ticket.numeroPedido());
                    CalculadoraUrgencia.ResultadoUrgencia resultado = calculadoraUrgencia.calcular(ticket, diasRetraso);
                    return new TicketEnFilaResponse(ticket, resultado.puntaje(), resultado.razones());
                })
                .sorted(Comparator
                        .comparingInt(TicketEnFilaResponse::puntaje).reversed()
                        .thenComparing(
                                item -> item.ticket().fechaCreacion(),
                                Comparator.nullsLast(Comparator.naturalOrder())
                        ))
                .toList();
    }
}

