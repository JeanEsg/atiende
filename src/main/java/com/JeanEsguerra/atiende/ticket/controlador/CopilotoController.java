package com.JeanEsguerra.atiende.ticket.controlador;

import com.JeanEsguerra.atiende.ticket.dto.BorradorRespuesta;
import com.JeanEsguerra.atiende.ticket.dto.ClasificacionRespuesta;
import com.JeanEsguerra.atiende.ticket.servicio.BorradorService;
import com.JeanEsguerra.atiende.ticket.servicio.ClasificacionServicio;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
public class CopilotoController {

    private final ClasificacionServicio clasificacionServicio;
    private final BorradorService borradorService;

    public CopilotoController(ClasificacionServicio clasificacionServicio, BorradorService borradorService) {
        this.clasificacionServicio = clasificacionServicio;
        this.borradorService = borradorService;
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

