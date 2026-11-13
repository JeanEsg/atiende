package com.JeanEsguerra.atiende.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TurnoChat(
        @NotNull(message = "El rol del turno es obligatorio")
        RolTurno rol,

        @NotBlank(message = "El texto del turno no puede estar vacío")
        @Size(max = 500, message = "El turno no puede superar los 500 caracteres")
        String texto
) {
}

