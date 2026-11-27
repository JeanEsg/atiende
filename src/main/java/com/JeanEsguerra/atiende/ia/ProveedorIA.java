package com.JeanEsguerra.atiende.ia;

import com.JeanEsguerra.atiende.ia.dto.RespuestaIA;
import com.JeanEsguerra.atiende.ia.excepcion.ProveedorIAException;

public interface ProveedorIA {
    String nombre();
    RespuestaIA completar(String instrucciones, String mensaje);

    default RespuestaIA completarConArchivo(
            String instrucciones,
            String mensaje,
            byte[] archivo,
            String tipoArchivo
    ) {
        throw new ProveedorIAException(nombre(), "no soporta archivos adjuntos", true);
    }
}

