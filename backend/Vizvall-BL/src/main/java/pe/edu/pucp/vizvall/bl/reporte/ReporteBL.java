package pe.edu.pucp.vizvall.bl.reporte;

import pe.edu.pucp.vizvall.model.reporte.ReporteFinanciero;

import java.time.LocalDate;

public interface ReporteBL {
    ReporteFinanciero generarReporteFinanciero(LocalDate fechaInicio, LocalDate fechaFin);

    byte[] generarReporteFinancieroPdf(LocalDate fechaInicio, LocalDate fechaFin, double metaDiaria);
}

