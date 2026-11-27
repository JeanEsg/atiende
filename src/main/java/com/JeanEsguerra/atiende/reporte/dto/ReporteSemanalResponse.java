package com.JeanEsguerra.atiende.reporte.dto;

import com.JeanEsguerra.atiende.ia.dto.FacturaIA;

import java.time.LocalDate;

public record ReporteSemanalResponse(
        LocalDate desde,
        LocalDate hasta,
        CifrasSemana cifras,
        String resumenEjecutivo,
        FacturaIA factura
) {
}

