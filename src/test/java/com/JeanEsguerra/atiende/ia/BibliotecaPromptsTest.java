package com.JeanEsguerra.atiende.ia;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BibliotecaPromptsTest {

    private BibliotecaPrompts bibliotecaPrompts;

    @BeforeEach
    void setUp() {
        bibliotecaPrompts = new BibliotecaPrompts();
    }

    @Test
    @DisplayName("cargar_nombreExistenteSinVariables_retornaContenidoPrompt")
    void cargar_nombreExistenteSinVariables_retornaContenidoPrompt() {
        String prompt = bibliotecaPrompts.cargar("sentimiento");

        assertNotNull(prompt);
        assertTrue(prompt.contains("MOLESTO, NEUTRAL o CONTENTO"));
        assertFalse(prompt.contains("{{"));
    }

    @Test
    @DisplayName("cargar_nombreExistenteConVariables_reemplazaVariablesExitosamente")
    void cargar_nombreExistenteConVariables_reemplazaVariablesExitosamente() {
        Map<String, String> variables = Map.of(
                "cliente", "Carlos",
                "formato", "amigable",
                "datos", "Pedido #123 entregado"
        );

        String prompt = bibliotecaPrompts.cargar("borrador-respuesta", variables);

        assertNotNull(prompt);
        assertTrue(prompt.contains("Nombre del cliente: Carlos"));
        assertTrue(prompt.contains("Formato: amigable"));
        assertTrue(prompt.contains("Pedido #123 entregado"));
        assertFalse(prompt.contains("{{"));
    }

    @Test
    @DisplayName("cargar_promptInexistente_lanzaIllegalStateException")
    void cargar_promptInexistente_lanzaIllegalStateException() {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> bibliotecaPrompts.cargar("no-existe")
        );

        assertTrue(exception.getMessage().contains("No existe el prompt 'no-existe'"));
    }

    @Test
    @DisplayName("cargar_variablesIncompletas_lanzaIllegalStateException")
    void cargar_variablesIncompletas_lanzaIllegalStateException() {
        Map<String, String> variables = Map.of("cliente", "Carlos");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> bibliotecaPrompts.cargar("borrador-respuesta", variables)
        );

        assertTrue(exception.getMessage().contains("tiene variables sin reemplazar"));
    }
}

