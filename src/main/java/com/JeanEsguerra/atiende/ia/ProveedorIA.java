package com.JeanEsguerra.atiende.ia;

import com.JeanEsguerra.atiende.ia.dto.RespuestaIA;

public interface ProveedorIA {
    String nombre();
    RespuestaIA completar(String instrucciones, String mensaje);
}

