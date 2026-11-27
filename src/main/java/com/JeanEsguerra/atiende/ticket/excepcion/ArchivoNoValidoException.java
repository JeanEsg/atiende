package com.JeanEsguerra.atiende.ticket.excepcion;

public class ArchivoNoValidoException extends RuntimeException {

    public ArchivoNoValidoException(String mensaje) {
        super(mensaje);
    }
}

