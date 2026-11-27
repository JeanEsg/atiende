package com.JeanEsguerra.atiende.ticket.servicio;

import com.JeanEsguerra.atiende.ticket.dto.ActualizarEstadoTicketRequest;
import com.JeanEsguerra.atiende.ticket.dto.ClasificacionIA;
import com.JeanEsguerra.atiende.ticket.dto.CrearTicketRequest;
import com.JeanEsguerra.atiende.ticket.dto.TicketRespuesta;
import com.JeanEsguerra.atiende.ticket.excepcion.TicketNoEncontradoException;
import com.JeanEsguerra.atiende.ticket.excepcion.TransicionEstadoNoPermitidaException;
import com.JeanEsguerra.atiende.ticket.mapeador.TicketMapeador;
import com.JeanEsguerra.atiende.ticket.modelo.EstadoIA;
import com.JeanEsguerra.atiende.ticket.modelo.EstadoTicket;
import com.JeanEsguerra.atiende.ticket.modelo.Ticket;
import com.JeanEsguerra.atiende.ticket.repositorio.TicketRepositorio;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketServicio {

    private final TicketRepositorio ticketRepositorio;
    private final TicketMapeador ticketMapeador;

    public TicketServicio(TicketRepositorio ticketRepositorio, TicketMapeador ticketMapeador) {
        this.ticketRepositorio = ticketRepositorio;
        this.ticketMapeador = ticketMapeador;
    }

    @Transactional
    public TicketRespuesta crear(CrearTicketRequest request) {
        Ticket ticket = ticketMapeador.aEntidad(request);
        ticket.setEstadoIA(EstadoIA.PENDIENTE);
        ticket.setIntentosIA(0);
        Ticket ticketGuardado = ticketRepositorio.save(ticket);
        return ticketMapeador.aDto(ticketGuardado);
    }

    @Transactional(readOnly = true)
    public List<TicketRespuesta> listar(EstadoTicket estado) {
        List<Ticket> tickets;
        if (estado != null) {
            tickets = ticketRepositorio.findByEstadoOrderByFechaCreacionDesc(estado);
        } else {
            tickets = ticketRepositorio.findAllByOrderByFechaCreacionDesc();
        }
        return tickets.stream()
                .map(ticketMapeador::aDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TicketRespuesta buscarPorId(Long id) {
        Ticket ticket = obtenerTicket(id);
        return ticketMapeador.aDto(ticket);
    }

    @Transactional
    public TicketRespuesta cambiarEstado(Long id, ActualizarEstadoTicketRequest request) {
        Ticket ticket = obtenerTicket(id);

        if (!ticket.getEstado().puedeCambiarA(request.estado())) {
            throw new TransicionEstadoNoPermitidaException(ticket.getEstado(), request.estado());
        }

        ticket.setEstado(request.estado());
        Ticket ticketActualizado = ticketRepositorio.saveAndFlush(ticket);
        return ticketMapeador.aDto(ticketActualizado);
    }

    @Transactional
    public TicketRespuesta aplicarClasificacion(
            Long id,
            ClasificacionIA clasificacion,
            Integer numeroPedido,
            LocalDate fechaLimite
    ) {
        Ticket ticket = obtenerTicket(id);
        ticket.setCategoria(clasificacion.categoria());
        ticket.setPrioridad(clasificacion.prioridad());
        ticket.setSentimiento(clasificacion.sentimiento());
        ticket.setResumen(clasificacion.resumen());
        ticket.setNumeroPedido(numeroPedido);
        ticket.setFechaLimite(fechaLimite);
        ticket.setEstadoIA(EstadoIA.CLASIFICADO);

        Ticket ticketGuardado = ticketRepositorio.saveAndFlush(ticket);
        return ticketMapeador.aDto(ticketGuardado);
    }

    @Transactional(readOnly = true)
    public List<TicketRespuesta> pendientesDeClasificar(int cantidad) {
        int limite = Math.max(1, cantidad);
        return ticketRepositorio.findByEstadoIAOrderByFechaCreacionAsc(EstadoIA.PENDIENTE, PageRequest.of(0, limite))
                .stream()
                .map(ticketMapeador::aDto)
                .toList();
    }

    @Transactional
    public void registrarFalloIA(Long id, int maximoIntentos) {
        Ticket ticket = obtenerTicket(id);
        int nuevosIntentos = ticket.getIntentosIA() + 1;
        ticket.setIntentosIA(nuevosIntentos);
        if (nuevosIntentos >= maximoIntentos) {
            ticket.setEstadoIA(EstadoIA.FALLIDO);
        }
        ticketRepositorio.saveAndFlush(ticket);
    }

    @Transactional(readOnly = true)
    public List<TicketRespuesta> listarPorAtender() {
        return ticketRepositorio.findByEstadoIn(List.of(EstadoTicket.ABIERTO, EstadoTicket.EN_PROCESO))
                .stream()
                .map(ticketMapeador::aDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TicketRespuesta> creadosDesde(LocalDateTime desde) {
        return ticketRepositorio.findByFechaCreacionGreaterThanEqual(desde)
                .stream()
                .map(ticketMapeador::aDto)
                .toList();
    }

    private Ticket obtenerTicket(Long id) {
        return ticketRepositorio.findById(id)
                .orElseThrow(() -> new TicketNoEncontradoException(id));
    }
}
