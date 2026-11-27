package com.JeanEsguerra.atiende.ticket.controlador;

import com.JeanEsguerra.atiende.ticket.dto.BorradorRespuesta;
import com.JeanEsguerra.atiende.ticket.dto.ClasificacionRespuesta;
import com.JeanEsguerra.atiende.ticket.dto.TicketEnFilaResponse;
import com.JeanEsguerra.atiende.ticket.servicio.BorradorService;
import com.JeanEsguerra.atiende.ticket.servicio.ClasificacionServicio;
import com.JeanEsguerra.atiende.ticket.servicio.FilaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class CopilotoController {

    private final ClasificacionServicio clasificacionServicio;
    private final BorradorService borradorService;
    private final FilaService filaService;

    public CopilotoController(
            ClasificacionServicio clasificacionServicio,
            BorradorService borradorService,
            FilaService filaService
    ) {
        this.clasificacionServicio = clasificacionServicio;
        this.borradorService = borradorService;
        this.filaService = filaService;
    }

    @GetMapping("/fila")
    public List<TicketEnFilaResponse> obtenerFila() {
        return filaService.obtenerFila();
    }

    @PostMapping("/{id}/clasificacion")
    public ClasificacionRespuesta clasificar(@PathVariable Long id) {
        return clasificacionServicio.clasificar(id);
    }

    @PostMapping("/{id}/borrador")
    public BorradorRespuesta generarBorrador(@PathVariable Long id) {
        return borradorService.generarBorrador(id);
    }
}

