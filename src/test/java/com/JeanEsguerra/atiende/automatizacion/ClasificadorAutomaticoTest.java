package com.JeanEsguerra.atiende.automatizacion;

import com.JeanEsguerra.atiende.ia.excepcion.IaNoDisponibleException;
import com.JeanEsguerra.atiende.ia.excepcion.RespuestaIaInvalidaException;
import com.JeanEsguerra.atiende.ticket.dto.TicketRespuesta;
import com.JeanEsguerra.atiende.ticket.modelo.CanalTicket;
import com.JeanEsguerra.atiende.ticket.modelo.EstadoTicket;
import com.JeanEsguerra.atiende.ticket.modelo.PrioridadTicket;
import com.JeanEsguerra.atiende.ticket.servicio.ClasificacionServicio;
import com.JeanEsguerra.atiende.ticket.servicio.TicketServicio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClasificadorAutomaticoTest {

    @Mock
    private TicketServicio ticketServicio;

    @Mock
    private ClasificacionServicio clasificacionServicio;

    private ClasificadorAutomatico clasificadorAutomatico;

    @BeforeEach
    void setUp() {
        AutomatizacionProperties propiedades = new AutomatizacionProperties(20000, 5, 3);
        clasificadorAutomatico = new ClasificadorAutomatico(ticketServicio, clasificacionServicio, propiedades);
    }

    @Test
    @DisplayName("clasificarPendientes_respuestaInvalida_registraFalloYContinuaConElSiguiente")
    void clasificarPendientes_respuestaInvalida_registraFalloYContinuaConElSiguiente() {
        TicketRespuesta t1 = ticketPendiente(1L);
        TicketRespuesta t2 = ticketPendiente(2L);

        when(ticketServicio.pendientesDeClasificar(5)).thenReturn(List.of(t1, t2));
        when(clasificacionServicio.clasificar(1L)).thenThrow(new RespuestaIaInvalidaException("JSON inválido"));

        clasificadorAutomatico.clasificarPendientes();

        verify(ticketServicio).registrarFalloIA(1L, 3);
        verify(clasificacionServicio).clasificar(2L);
        verify(ticketServicio, never()).registrarFalloIA(2L, 3);
    }

    @Test
    @DisplayName("clasificarPendientes_iaNoDisponible_detieneLaVueltaSinSumarIntentos")
    void clasificarPendientes_iaNoDisponible_detieneLaVueltaSinSumarIntentos() {
        TicketRespuesta t1 = ticketPendiente(1L);
        TicketRespuesta t2 = ticketPendiente(2L);

        when(ticketServicio.pendientesDeClasificar(5)).thenReturn(List.of(t1, t2));
        when(clasificacionServicio.clasificar(1L)).thenThrow(new IaNoDisponibleException("Sin conexión"));

        clasificadorAutomatico.clasificarPendientes();

        verify(ticketServicio, never()).registrarFalloIA(anyLong(), anyInt());
        verify(clasificacionServicio, never()).clasificar(2L);
    }

    private TicketRespuesta ticketPendiente(Long id) {
        return new TicketRespuesta(
                id, "Cliente", "cliente@correo.com", CanalTicket.WHATSAPP, "Mensaje",
                EstadoTicket.ABIERTO, PrioridadTicket.MEDIA, LocalDateTime.now(), LocalDateTime.now()
        );
    }
}

