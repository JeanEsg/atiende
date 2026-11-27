package com.JeanEsguerra.atiende.ticket.servicio;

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

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculadoraUrgenciaTest {

    private CalculadoraUrgencia calculadora;

    @BeforeEach
    void setUp() {
        calculadora = new CalculadoraUrgencia();
    }

    @Test
    @DisplayName("calcular_casoLauraSpec_retorna95PuntosYCuatroRazones")
    void calcular_casoLauraSpec_retorna95PuntosYCuatroRazones() {
        LocalDate hoy = LocalDate.of(2026, 5, 10);
        TicketRespuesta laura = ticketCon(PrioridadTicket.URGENTE, Sentimiento.MOLESTO, hoy.plusDays(1));

        CalculadoraUrgencia.ResultadoUrgencia resultado = calculadora.calcular(laura, 3, hoy);

        assertEquals(95, resultado.puntaje());
        assertEquals(4, resultado.razones().size());
    }

    @Test
    @DisplayName("calcular_fechaLimiteEn3A7DiasYRetrasoAlto_aplicaTopeDe20EnRetraso")
    void calcular_fechaLimiteEn3A7DiasYRetrasoAlto_aplicaTopeDe20EnRetraso() {
        LocalDate hoy = LocalDate.of(2026, 5, 10);
        TicketRespuesta ticket = ticketCon(PrioridadTicket.ALTA, Sentimiento.NEUTRAL, hoy.plusDays(5));

        CalculadoraUrgencia.ResultadoUrgencia resultado = calculadora.calcular(ticket, 10, hoy);

        // ALTA (30) + fecha límite 3..7 días (10) + retraso tope (20) = 60
        assertEquals(60, resultado.puntaje());
        assertEquals(3, resultado.razones().size());
    }

    @Test
    @DisplayName("calcular_ticketBajaSinFechaNiRetraso_retorna5PuntosYUnaRazon")
    void calcular_ticketBajaSinFechaNiRetraso_retorna5PuntosYUnaRazon() {
        LocalDate hoy = LocalDate.of(2026, 5, 10);
        TicketRespuesta ticket = ticketCon(PrioridadTicket.BAJA, Sentimiento.CONTENTO, hoy.plusDays(20));

        CalculadoraUrgencia.ResultadoUrgencia resultado = calculadora.calcular(ticket, 0, hoy);

        assertEquals(5, resultado.puntaje());
        assertEquals(1, resultado.razones().size());
    }

    private TicketRespuesta ticketCon(PrioridadTicket prioridad, Sentimiento sentimiento, LocalDate fechaLimite) {
        return new TicketRespuesta(
                1L, "Laura", "laura@correo.com", CanalTicket.WHATSAPP, "Mensaje",
                EstadoTicket.ABIERTO, prioridad, Categoria.ENVIO, sentimiento,
                "Resumen", 1045, LocalDateTime.now(), LocalDateTime.now(),
                fechaLimite, EstadoIA.CLASIFICADO
        );
    }
}

