package com.JeanEsguerra.atiende.pedido.servicio;

import com.JeanEsguerra.atiende.pedido.modelo.EstadoPedido;
import com.JeanEsguerra.atiende.pedido.modelo.Pedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PedidoServiceTest {

    private PedidoService pedidoService;

    @BeforeEach
    void setUp() {
        pedidoService = new PedidoService();
    }

    @Test
    @DisplayName("buscarPorNumero_pedidosEnMemoria_retornaPedidosCorrectos")
    void buscarPorNumero_pedidosEnMemoria_retornaPedidosCorrectos() {
        Optional<Pedido> p1045 = pedidoService.buscarPorNumero(1045L);
        Optional<Pedido> p1046 = pedidoService.buscarPorNumero(1046L);
        Optional<Pedido> p1050 = pedidoService.buscarPorNumero(1050L);

        assertTrue(p1045.isPresent());
        assertEquals("Café Nariño Origen Especial 500g", p1045.get().producto());
        assertEquals("TransAndina", p1045.get().transportadora());
        assertEquals("TA-778201", p1045.get().numeroGuia());
        assertEquals(EstadoPedido.ENVIADO, p1045.get().estado());

        assertTrue(p1046.isPresent());
        assertEquals(EstadoPedido.ENTREGADO, p1046.get().estado());

        assertTrue(p1050.isPresent());
        assertEquals(EstadoPedido.EN_PREPARACION, p1050.get().estado());
    }

    @Test
    @DisplayName("datosVerificados_pedido1045ConRetraso_incluyeTransportadoraGuiaYDiasDeRetraso")
    void datosVerificados_pedido1045ConRetraso_incluyeTransportadoraGuiaYDiasDeRetraso() {
        String datos = pedidoService.datosVerificados(1045L);

        assertTrue(datos.contains("TransAndina"));
        assertTrue(datos.contains("TA-778201"));
        assertTrue(datos.contains("3 días de retraso"));
    }

    @Test
    @DisplayName("datosVerificados_pedidoInexistenteONulo_retornaCadenaVacia")
    void datosVerificados_pedidoInexistenteONulo_retornaCadenaVacia() {
        assertEquals("", pedidoService.datosVerificados(9999L));
        assertEquals("", pedidoService.datosVerificados((Long) null));
    }

    @Test
    @DisplayName("buscarPorNumero_pedido1047_estaPendienteDePagoYTieneTotal")
    void buscarPorNumero_pedido1047_estaPendienteDePagoYTieneTotal() {
        Optional<Pedido> p1047 = pedidoService.buscarPorNumero(1047L);

        assertTrue(p1047.isPresent());
        assertEquals(EstadoPedido.PENDIENTE_PAGO, p1047.get().estado());
        assertTrue(p1047.get().total().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    @DisplayName("diasDeRetraso_calculaRetrasoCorrectoSegunEstadoYFecha")
    void diasDeRetraso_calculaRetrasoCorrectoSegunEstadoYFecha() {
        assertEquals(3, pedidoService.diasDeRetraso(1045L));
        assertEquals(3, pedidoService.diasDeRetraso(1045));
        assertEquals(0, pedidoService.diasDeRetraso(1046L));
        assertEquals(0, pedidoService.diasDeRetraso(1047L));
        assertEquals(0, pedidoService.diasDeRetraso(1050L));
        assertEquals(0, pedidoService.diasDeRetraso((Integer) null));
    }
}
