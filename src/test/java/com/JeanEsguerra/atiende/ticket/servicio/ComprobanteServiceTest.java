package com.JeanEsguerra.atiende.ticket.servicio;

import com.JeanEsguerra.atiende.ia.AsistenteIA;
import com.JeanEsguerra.atiende.ia.BibliotecaPrompts;
import com.JeanEsguerra.atiende.ia.LectorJsonIA;
import com.JeanEsguerra.atiende.ia.dto.RespuestaIA;
import com.JeanEsguerra.atiende.pedido.servicio.PedidoService;
import com.JeanEsguerra.atiende.ticket.dto.ComprobanteIA;
import com.JeanEsguerra.atiende.ticket.dto.ComprobanteResponse;
import com.JeanEsguerra.atiende.ticket.dto.TicketRespuesta;
import com.JeanEsguerra.atiende.ticket.excepcion.ArchivoNoValidoException;
import com.JeanEsguerra.atiende.ticket.modelo.CanalTicket;
import com.JeanEsguerra.atiende.ticket.modelo.EstadoIA;
import com.JeanEsguerra.atiende.ticket.modelo.EstadoTicket;
import com.JeanEsguerra.atiende.ticket.modelo.PrioridadTicket;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComprobanteServiceTest {

    @Mock
    private TicketServicio ticketServicio;

    @Mock
    private AsistenteIA asistenteIA;

    @Mock
    private BibliotecaPrompts bibliotecaPrompts;

    @Mock
    private LectorJsonIA lectorJsonIA;

    private PedidoService pedidoService;
    private ComprobanteService comprobanteService;

    @BeforeEach
    void setUp() {
        pedidoService = new PedidoService();
        comprobanteService = new ComprobanteService(
                ticketServicio,
                pedidoService,
                asistenteIA,
                bibliotecaPrompts,
                lectorJsonIA
        );
    }

    @Test
    @DisplayName("verificar_noEsComprobante_retornaNoEsComprobante")
    void verificar_noEsComprobante_retornaNoEsComprobante() {
        ComprobanteIA extraido = new ComprobanteIA(false, null, null, null, null, null);

        ComprobanteService.VerificacionComprobante verificacion = comprobanteService.verificar(extraido, 1047);

        assertEquals(ComprobanteResponse.Resultado.NO_ES_COMPROBANTE, verificacion.resultado());
    }

    @Test
    @DisplayName("verificar_pedidoInexistente_retornaPedidoNoEncontrado")
    void verificar_pedidoInexistente_retornaPedidoNoEncontrado() {
        ComprobanteIA extraido = new ComprobanteIA(true, "Bancolombia", new BigDecimal("85000"), "2026-11-26", "REF1", 9999);

        ComprobanteService.VerificacionComprobante verificacion = comprobanteService.verificar(extraido, null);

        assertEquals(ComprobanteResponse.Resultado.PEDIDO_NO_ENCONTRADO, verificacion.resultado());
    }

    @Test
    @DisplayName("verificar_pedidoEnviado_retornaPedidoNoEsperaPago")
    void verificar_pedidoEnviado_retornaPedidoNoEsperaPago() {
        ComprobanteIA extraido = new ComprobanteIA(true, "Bancolombia", new BigDecimal("65000"), "2026-11-26", "REF1", 1045);

        ComprobanteService.VerificacionComprobante verificacion = comprobanteService.verificar(extraido, 1045);

        assertEquals(ComprobanteResponse.Resultado.PEDIDO_NO_ESPERA_PAGO, verificacion.resultado());
    }

    @Test
    @DisplayName("verificar_pedido1047ValorDistinto_retornaValorDistinto")
    void verificar_pedido1047ValorDistinto_retornaValorDistinto() {
        ComprobanteIA extraido = new ComprobanteIA(true, "Nequi", new BigDecimal("50000"), "2026-11-26", "REF2", 1047);

        ComprobanteService.VerificacionComprobante verificacion = comprobanteService.verificar(extraido, null);

        assertEquals(ComprobanteResponse.Resultado.VALOR_DISTINTO, verificacion.resultado());
        assertEquals(new BigDecimal("85000"), verificacion.valorEsperado());
    }

    @Test
    @DisplayName("verificar_pedido1047ValorExacto_retornaCoincide")
    void verificar_pedido1047ValorExacto_retornaCoincide() {
        ComprobanteIA extraido = new ComprobanteIA(true, "Bancolombia", new BigDecimal("85000"), "2026-11-26", "REF3", null);

        ComprobanteService.VerificacionComprobante verificacion = comprobanteService.verificar(extraido, 1047);

        assertEquals(ComprobanteResponse.Resultado.COINCIDE, verificacion.resultado());
        assertEquals(1047L, verificacion.numeroPedido());
        assertEquals(new BigDecimal("85000"), verificacion.valorEsperado());
    }

    @Test
    @DisplayName("analizar_archivoTexto_lanzaArchivoNoValidoExceptionSinLlamarIA")
    void analizar_archivoTexto_lanzaArchivoNoValidoExceptionSinLlamarIA() {
        MockMultipartFile archivoTexto = new MockMultipartFile(
                "archivo", "notas.txt", "text/plain", "hola mundo".getBytes()
        );

        assertThrows(
                ArchivoNoValidoException.class,
                () -> comprobanteService.analizar(1L, archivoTexto)
        );
        verifyNoInteractions(asistenteIA);
    }

    @Test
    @DisplayName("analizar_imagenValidaPedido1047_retornaCoincideYSiguientePaso")
    void analizar_imagenValidaPedido1047_retornaCoincideYSiguientePaso() {
        MockMultipartFile imagen = new MockMultipartFile(
                "archivo", "comprobante.png", "image/png", new byte[]{1, 2, 3, 4}
        );
        TicketRespuesta ticket = new TicketRespuesta(
                1L, "Ana", "ana@correo.com", CanalTicket.WHATSAPP, "Adjunto pago",
                EstadoTicket.ABIERTO, PrioridadTicket.MEDIA, null, null, null, 1047,
                LocalDateTime.now(), LocalDateTime.now(), null, EstadoIA.PENDIENTE
        );
        RespuestaIA respuestaIA = new RespuestaIA("{}", "openai", "gemini", 100, 30, BigDecimal.ZERO, 200L);
        ComprobanteIA extraido = new ComprobanteIA(true, "Bancolombia", new BigDecimal("85000"), "2026-11-26", "REF123", 1047);

        when(ticketServicio.buscarPorId(1L)).thenReturn(ticket);
        when(bibliotecaPrompts.cargar("comprobante")).thenReturn("prompt comprobante");
        when(asistenteIA.completarConArchivo(eq("prompt comprobante"), anyString(), any(byte[].class), eq("image/png")))
                .thenReturn(respuestaIA);
        when(lectorJsonIA.leer(respuestaIA, ComprobanteIA.class)).thenReturn(extraido);

        ComprobanteResponse respuesta = comprobanteService.analizar(1L, imagen);

        assertNotNull(respuesta);
        assertEquals(ComprobanteResponse.Resultado.COINCIDE, respuesta.resultado());
        assertEquals(ComprobanteResponse.Resultado.COINCIDE.siguientePaso(), respuesta.siguientePaso());
        assertEquals(1047L, respuesta.numeroPedido());
        assertEquals(new BigDecimal("85000"), respuesta.valorEsperado());
    }
}

