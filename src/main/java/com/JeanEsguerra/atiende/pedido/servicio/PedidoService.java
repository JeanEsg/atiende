package com.JeanEsguerra.atiende.pedido.servicio;

import com.JeanEsguerra.atiende.pedido.modelo.EstadoPedido;
import com.JeanEsguerra.atiende.pedido.modelo.Pedido;
import org.springframework.stereotype.Service;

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
                        hoy.minusDays(3)
                ),
                1046L, new Pedido(
                        1046L,
                        "Café Huila Tradicional 250g",
                        EstadoPedido.ENTREGADO,
                        "ServiEntrega",
                        "SE-991200",
                        hoy.minusDays(1)
                ),
                1050L, new Pedido(
                        1050L,
                        "Café Sierra Nevada 500g",
                        EstadoPedido.EN_PREPARACION,
                        "Coordinadora",
                        "CO-334455",
                        hoy.plusDays(2)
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

    public String datosVerificados(Long numero) {
        Optional<Pedido> pedidoOpt = buscarPorNumero(numero);
        if (pedidoOpt.isEmpty()) {
            return "";
        }

        Pedido pedido = pedidoOpt.get();
        LocalDate hoy = LocalDate.now();
        StringBuilder sb = new StringBuilder();
        sb.append("Pedido #").append(pedido.numero()).append("\n");
        sb.append("Producto: ").append(pedido.producto()).append("\n");
        sb.append("Estado: ").append(pedido.estado()).append("\n");
        sb.append("Transportadora: ").append(pedido.transportadora()).append("\n");
        sb.append("Número de guía: ").append(pedido.numeroGuia()).append("\n");
        sb.append("Fecha estimada de entrega: ").append(pedido.entregaEstimada()).append("\n");

        if (pedido.estado() != EstadoPedido.ENTREGADO && pedido.entregaEstimada().isBefore(hoy)) {
            long diasRetraso = ChronoUnit.DAYS.between(pedido.entregaEstimada(), hoy);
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
