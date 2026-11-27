package com.JeanEsguerra.atiende.reporte.dto;

import java.util.Map;
import java.util.StringJoiner;

public record CifrasSemana(
        int total,
        Map<String, Long> porCategoria,
        Map<String, Long> porPrioridad,
        Map<String, Long> porSentimiento,
        long escaladosPorChatbot,
        long sinClasificar
) {
    public String comoTexto() {
        StringBuilder sb = new StringBuilder();
        sb.append("Total de tickets: ").append(total).append("\n");
        sb.append("Por categoría: ").append(formatearMapa(porCategoria)).append("\n");
        sb.append("Por prioridad: ").append(formatearMapa(porPrioridad)).append("\n");
        sb.append("Por sentimiento: ").append(formatearMapa(porSentimiento)).append("\n");
        sb.append("Escalados por chatbot (CHAT_WEB): ").append(escaladosPorChatbot).append("\n");
        sb.append("Sin clasificar (no CLASIFICADO): ").append(sinClasificar);
        return sb.toString();
    }

    private String formatearMapa(Map<String, Long> mapa) {
        if (mapa == null || mapa.isEmpty()) {
            return "ninguno";
        }
        StringJoiner joiner = new StringJoiner(", ");
        for (Map.Entry<String, Long> entrada : mapa.entrySet()) {
            joiner.add(entrada.getKey() + "=" + entrada.getValue());
        }
        return joiner.toString();
    }
}

