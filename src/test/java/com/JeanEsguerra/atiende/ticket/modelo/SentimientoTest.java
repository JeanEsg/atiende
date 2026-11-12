package com.JeanEsguerra.atiende.ticket.modelo;

import com.JeanEsguerra.atiende.ia.excepcion.RespuestaIaInvalidaException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SentimientoTest {

    @ParameterizedTest
    @ValueSource(strings = {"MOLESTO", "molesto", " Molesto\n", "`MOLESTO`", "\"MOLESTO\""})
    @DisplayName("desdeTexto_textoMolestoConFormato_retornaSentimientoMolesto")
    void desdeTexto_textoMolestoConFormato_retornaSentimientoMolesto(String texto) {
        assertEquals(Sentimiento.MOLESTO, Sentimiento.desdeTexto(texto));
    }

    @Test
    @DisplayName("desdeTexto_textoNeutral_retornaSentimientoNeutral")
    void desdeTexto_textoNeutral_retornaSentimientoNeutral() {
        assertEquals(Sentimiento.NEUTRAL, Sentimiento.desdeTexto("neutral"));
    }

    @Test
    @DisplayName("desdeTexto_textoContento_retornaSentimientoContento")
    void desdeTexto_textoContento_retornaSentimientoContento() {
        assertEquals(Sentimiento.CONTENTO, Sentimiento.desdeTexto("CONTENTO"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "FELIZ", "ENOJADO", "ALGO_MAS"})
    @DisplayName("desdeTexto_textoInvalido_lanzaRespuestaIaInvalidaException")
    void desdeTexto_textoInvalido_lanzaRespuestaIaInvalidaException(String texto) {
        assertThrows(RespuestaIaInvalidaException.class, () -> Sentimiento.desdeTexto(texto));
    }

    @Test
    @DisplayName("desdeTexto_null_lanzaRespuestaIaInvalidaException")
    void desdeTexto_null_lanzaRespuestaIaInvalidaException() {
        assertThrows(RespuestaIaInvalidaException.class, () -> Sentimiento.desdeTexto(null));
    }
}

