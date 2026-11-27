package pe.edu.pucp.vizvall.rs;

import org.junit.jupiter.api.Test;
import pe.edu.pucp.vizvall.bl.impl.reporte.ReporteBLImpl;
import pe.edu.pucp.vizvall.model.enums.TipoServicio;
import pe.edu.pucp.vizvall.model.reporte.ItemReporteVenta;
import pe.edu.pucp.vizvall.model.reporte.ReporteFinanciero;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportePdfTest {

    @Test
    void generaPdfValidoConDatosDePrueba() {
        ReporteFinanciero reporte = new ReporteFinanciero(
                "Reporte Financiero de Ventas",
                LocalDate.of(2026, 11, 1),
                LocalDate.of(2026, 11, 22)
        );
        reporte.agregarItemVenta(new ItemReporteVenta(
                "TRX-001", "Consulta Medicina General", TipoServicio.CONSULTA_MEDICA,
                "Medicina General", 120.0, 48.0, 72.0, LocalDate.of(2026, 11, 10)
        ));
        reporte.agregarItemVenta(new ItemReporteVenta(
                "TRX-002", "Ecografía Abdominal", TipoServicio.ECOGRAFIA,
                "Diagnóstico", 180.0, 135.0, 45.0, LocalDate.of(2026, 11, 12)
        ));

        ReporteBLImpl bl = new ReporteBLImpl();
        byte[] pdf = bl.exportarReporteAPdf(reporte, 2000.0);

        assertNotNull(pdf);
        assertTrue(pdf.length > 500, "El PDF debe tener contenido válido");
        String header = new String(pdf, 0, 5, StandardCharsets.US_ASCII);
        assertTrue(header.startsWith("%PDF-"), "La cabecera del archivo debe ser %PDF-");
    }
}
