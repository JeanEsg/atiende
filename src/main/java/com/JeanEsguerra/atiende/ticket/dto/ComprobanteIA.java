package com.JeanEsguerra.atiende.ticket.dto;

import java.math.BigDecimal;

public record ComprobanteIA(
        Boolean esComprobante,
        String banco,
        BigDecimal valor,
        String fecha,
        String referencia,
        Integer numeroPedido
) {
    public boolean estaCompleta() {
        return esComprobante != null;
    }
}

