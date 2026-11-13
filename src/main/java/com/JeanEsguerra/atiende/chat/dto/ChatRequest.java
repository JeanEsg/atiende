package com.JeanEsguerra.atiende.chat.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ChatRequest(
        @NotBlank(message = "El nombre del cliente es obligatorio")
        @Size(max = 100, message = "El nombre del cliente no puede superar los 100 caracteres")
        String clienteNombre,

        @NotBlank(message = "El contacto del cliente es obligatorio")
        @Size(max = 120, message = "El contacto del cliente no puede superar los 120 caracteres")
        String clienteContacto,

        Long numeroPedido,

        @NotEmpty(message = "El historial no puede estar vacío")
        @Size(max = 20, message = "El historial no puede tener más de 20 turnos")
        @Valid
        List<TurnoChat> historial
) {
    public enum Rol {
        CLIENTE,
        ASISTENTE
    }

    public record Turno(RolTurno rol, String texto) {
    }
}
