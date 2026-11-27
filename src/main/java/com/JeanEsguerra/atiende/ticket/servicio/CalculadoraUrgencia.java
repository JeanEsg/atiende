package com.JeanEsguerra.atiende.ticket.servicio;

import com.JeanEsguerra.atiende.ticket.dto.TicketRespuesta;
import com.JeanEsguerra.atiende.ticket.modelo.PrioridadTicket;
import com.JeanEsguerra.atiende.ticket.modelo.Sentimiento;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Component
public class CalculadoraUrgencia {

    public record ResultadoUrgencia(int puntaje, List<String> razones) {
    }

    public ResultadoUrgencia calcular(TicketRespuesta ticket, int diasDeRetraso) {
        return calcular(ticket, diasDeRetraso, LocalDate.now());
    }

    public ResultadoUrgencia calcular(TicketRespuesta ticket, int diasDeRetraso, LocalDate hoy) {
        int puntaje = 0;
        List<String> razones = new ArrayList<>();

        if (ticket.prioridad() != null) {
            int puntosPrioridad = puntosPorPrioridad(ticket.prioridad());
            if (puntosPrioridad > 0) {
                puntaje += puntosPrioridad;
                razones.add("Prioridad " + ticket.prioridad() + " (+" + puntosPrioridad + ")");
            }
        }

        if (ticket.sentimiento() == Sentimiento.MOLESTO) {
            puntaje += 15;
            razones.add("Cliente molesto (+15)");
        }

        if (ticket.fechaLimite() != null) {
            long diasRestantes = ChronoUnit.DAYS.between(hoy, ticket.fechaLimite());
            if (diasRestantes <= 2) {
                puntaje += 25;
                if (diasRestantes < 0) {
                    razones.add("Fecha límite vencida (+25)");
                } else {
                    razones.add("Fecha límite en 2 días o menos (+25)");
                }
            } else if (diasRestantes <= 7) {
                puntaje += 10;
                razones.add("Fecha límite en 3 a 7 días (+10)");
            }
        }

        if (diasDeRetraso > 0) {
            int puntosRetraso = Math.min(diasDeRetraso * 5, 20);
            puntaje += puntosRetraso;
            String etiquetaDias = diasDeRetraso == 1 ? "día" : "días";
            razones.add("Pedido con " + diasDeRetraso + " " + etiquetaDias + " de retraso (+" + puntosRetraso + ")");
        }

        int puntajeFinal = Math.min(puntaje, 100);
        return new ResultadoUrgencia(puntajeFinal, List.copyOf(razones));
    }

    private int puntosPorPrioridad(PrioridadTicket prioridad) {
        return switch (prioridad) {
            case URGENTE -> 40;
            case ALTA -> 30;
            case MEDIA -> 15;
            case BAJA -> 5;
        };
    }
}

