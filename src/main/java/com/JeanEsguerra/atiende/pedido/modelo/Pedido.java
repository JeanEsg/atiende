package com.JeanEsguerra.atiende.pedido.modelo;

import java.time.LocalDate;

public record Pedido(
        Long numero,
        String producto,
        EstadoPedido estado,
        String transportadora,
        String numeroGuia,
        LocalDate entregaEstimada
) {
}
