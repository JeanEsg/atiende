package com.JeanEsguerra.atiende.pedido.servicio;

import com.JeanEsguerra.atiende.pedido.modelo.EstadoPedido;
import com.JeanEsguerra.atiende.pedido.modelo.Pedido;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;

@Service
public class PedidoService {

    private final Map<Long, Pedido> pedidos;

    public PedidoService() {
        LocalDate hoy = LocalDate.now();
        this.pedidos = Map.of(
                1045L, new Pedido(
                        1045L,
                        "Café Nariño Origen Especial 500g",
                        EstadoPedido.ENVIADO,
                        "TransAndina",
                        "TA-778201",
                        hoy.minusDays(3),
                        new BigDecimal("65000")
                ),
                1046L, new Pedido(
                        1046L,
                        "Café Huila Tradicional 250g",
                        EstadoPedido.ENTREGADO,
                        "ServiEntrega",
                        "SE-991200",
                        hoy.minusDays(1),
                        new BigDecimal("42000")
                ),
                1047L, new Pedido(
                        1047L,
                        "Café Geisha Especial 500g",
                        EstadoPedido.PENDIENTE_PAGO,
                        null,
                        null,
                        null,
                        new BigDecimal("85000")
                ),
                1050L, new Pedido(
                        1050L,
                        "Café Sierra Nevada 500g",
                        EstadoPedido.EN_PREPARACION,
                        "Coordinadora",
                        "CO-334455",
                        hoy.plusDays(2),
                        new BigDecimal("72000")
                )
        );
    }

    public Optional<Pedido> buscarPorNumero(Long numero) {
        if (numero == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(pedidos.get(numero));
    }

    public Optional<Pedido> buscarPorNumero(Integer numero) {
        if (numero == null) {
            return Optional.empty();
        }
        return buscarPorNumero(numero.longValue());
    }

    public int diasDeRetraso(Long numero) {
        Optional<Pedido> pedidoOpt = buscarPorNumero(numero);
        if (pedidoOpt.isEmpty()) {
            return 0;
        }
        Pedido pedido = pedidoOpt.get();
        if (pedido.estado() == EstadoPedido.ENTREGADO
                || pedido.estado() == EstadoPedido.PENDIENTE_PAGO
                || pedido.entregaEstimada() == null) {
            return 0;
        }
        LocalDate hoy = LocalDate.now();
        if (!pedido.entregaEstimada().isBefore(hoy)) {
            return 0;
        }
        return (int) ChronoUnit.DAYS.between(pedido.entregaEstimada(), hoy);
    }

    public int diasDeRetraso(Integer numero) {
        if (numero == null) {
            return 0;
        }
        return diasDeRetraso(numero.longValue());
    }

    public String datosVerificados(Long numero) {
        Optional<Pedido> pedidoOpt = buscarPorNumero(numero);
        if (pedidoOpt.isEmpty()) {
            return "";
        }

        Pedido pedido = pedidoOpt.get();
        StringBuilder sb = new StringBuilder();
        sb.append("Pedido #").append(pedido.numero()).append("\n");
        sb.append("Producto: ").append(pedido.producto()).append("\n");
        sb.append("Estado: ").append(pedido.estado()).append("\n");
        if (pedido.transportadora() != null) {
            sb.append("Transportadora: ").append(pedido.transportadora()).append("\n");
        }
        if (pedido.numeroGuia() != null) {
            sb.append("Número de guía: ").append(pedido.numeroGuia()).append("\n");
        }
        if (pedido.entregaEstimada() != null) {
            sb.append("Fecha estimada de entrega: ").append(pedido.entregaEstimada()).append("\n");
        }

        int diasRetraso = diasDeRetraso(numero);
        if (diasRetraso > 0) {
            sb.append("Días de retraso: ").append(diasRetraso).append(" días de retraso\n");
        }

        return sb.toString().trim();
    }

    public String datosVerificados(Integer numero) {
        if (numero == null) {
            return "";
        }
        return datosVerificados(numero.longValue());
    }
}
