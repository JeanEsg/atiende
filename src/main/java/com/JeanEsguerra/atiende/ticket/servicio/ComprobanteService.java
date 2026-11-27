package com.JeanEsguerra.atiende.ticket.servicio;

import com.JeanEsguerra.atiende.ia.AsistenteIA;
import com.JeanEsguerra.atiende.ia.BibliotecaPrompts;
import com.JeanEsguerra.atiende.ia.LectorJsonIA;
import com.JeanEsguerra.atiende.ia.dto.FacturaIA;
import com.JeanEsguerra.atiende.ia.dto.RespuestaIA;
import com.JeanEsguerra.atiende.ia.excepcion.RespuestaIaInvalidaException;
import com.JeanEsguerra.atiende.pedido.modelo.EstadoPedido;
import com.JeanEsguerra.atiende.pedido.modelo.Pedido;
import com.JeanEsguerra.atiende.pedido.servicio.PedidoService;
import com.JeanEsguerra.atiende.ticket.dto.ComprobanteIA;
import com.JeanEsguerra.atiende.ticket.dto.ComprobanteResponse;
import com.JeanEsguerra.atiende.ticket.dto.TicketRespuesta;
import com.JeanEsguerra.atiende.ticket.excepcion.ArchivoNoValidoException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service
public class ComprobanteService {

    private static final Set<String> TIPOS_PERMITIDOS = Set.of(
            "image/png",
            "image/jpeg",
            "application/pdf"
    );

    public record VerificacionComprobante(
            ComprobanteResponse.Resultado resultado,
            Long numeroPedido,
            BigDecimal valorEsperado
    ) {
    }

    private final TicketServicio ticketServicio;
    private final PedidoService pedidoService;
    private final AsistenteIA asistenteIA;
    private final BibliotecaPrompts bibliotecaPrompts;
    private final LectorJsonIA lectorJsonIA;

    public ComprobanteService(
            TicketServicio ticketServicio,
            PedidoService pedidoService,
            AsistenteIA asistenteIA,
            BibliotecaPrompts bibliotecaPrompts,
            LectorJsonIA lectorJsonIA
    ) {
        this.ticketServicio = ticketServicio;
        this.pedidoService = pedidoService;
        this.asistenteIA = asistenteIA;
        this.bibliotecaPrompts = bibliotecaPrompts;
        this.lectorJsonIA = lectorJsonIA;
    }

    public ComprobanteResponse analizar(Long ticketId, MultipartFile archivo) {
        String tipoArchivo = validarYNormalizarTipo(archivo);
        TicketRespuesta ticket = ticketServicio.buscarPorId(ticketId);

        byte[] contenido = leerBytes(archivo);
        String instrucciones = bibliotecaPrompts.cargar("comprobante");
        RespuestaIA respuestaIA = asistenteIA.completarConArchivo(
                instrucciones,
                "Extrae los datos de este archivo.",
                contenido,
                tipoArchivo
        );

        ComprobanteIA extraido = lectorJsonIA.leer(respuestaIA, ComprobanteIA.class);
        if (!extraido.estaCompleta()) {
            throw new RespuestaIaInvalidaException("La respuesta de comprobante devuelta por la IA no está completa");
        }

        VerificacionComprobante verificacion = verificar(extraido, ticket.numeroPedido());
        return new ComprobanteResponse(
                verificacion.resultado(),
                verificacion.resultado().siguientePaso(),
                extraido,
                verificacion.numeroPedido(),
                verificacion.valorEsperado(),
                FacturaIA.de(respuestaIA)
        );
    }

    public VerificacionComprobante verificar(ComprobanteIA extraido, Integer numeroPedidoTicket) {
        if (extraido == null || !Boolean.TRUE.equals(extraido.esComprobante())) {
            return new VerificacionComprobante(ComprobanteResponse.Resultado.NO_ES_COMPROBANTE, null, null);
        }

        Integer numeroResuelto = extraido.numeroPedido() != null ? extraido.numeroPedido() : numeroPedidoTicket;
        if (numeroResuelto == null) {
            return new VerificacionComprobante(ComprobanteResponse.Resultado.PEDIDO_NO_ENCONTRADO, null, null);
        }

        Optional<Pedido> pedidoOpt = pedidoService.buscarPorNumero(numeroResuelto);
        if (pedidoOpt.isEmpty()) {
            return new VerificacionComprobante(
                    ComprobanteResponse.Resultado.PEDIDO_NO_ENCONTRADO,
                    numeroResuelto.longValue(),
                    null
            );
        }

        Pedido pedido = pedidoOpt.get();
        if (pedido.estado() != EstadoPedido.PENDIENTE_PAGO) {
            return new VerificacionComprobante(
                    ComprobanteResponse.Resultado.PEDIDO_NO_ESPERA_PAGO,
                    pedido.numero(),
                    pedido.total()
            );
        }

        if (extraido.valor() == null
                || pedido.total() == null
                || extraido.valor().compareTo(pedido.total()) != 0) {
            return new VerificacionComprobante(
                    ComprobanteResponse.Resultado.VALOR_DISTINTO,
                    pedido.numero(),
                    pedido.total()
            );
        }

        return new VerificacionComprobante(
                ComprobanteResponse.Resultado.COINCIDE,
                pedido.numero(),
                pedido.total()
        );
    }

    private String validarYNormalizarTipo(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ArchivoNoValidoException("Debe adjuntar un archivo no vacío");
        }

        String contentType = archivo.getContentType();
        if (contentType == null || contentType.isBlank()) {
            throw new ArchivoNoValidoException("No se pudo determinar el tipo del archivo");
        }

        String normalizado = contentType.split(";")[0].trim().toLowerCase(Locale.ROOT);
        if ("image/jpg".equals(normalizado)) {
            normalizado = "image/jpeg";
        }

        if (!TIPOS_PERMITIDOS.contains(normalizado)) {
            throw new ArchivoNoValidoException("Tipo de archivo no permitido; solo se aceptan PNG, JPG o PDF");
        }
        return normalizado;
    }

    private byte[] leerBytes(MultipartFile archivo) {
        try {
            return archivo.getBytes();
        } catch (IOException ex) {
            throw new ArchivoNoValidoException("No se pudo leer el archivo adjunto");
        }
    }
}

