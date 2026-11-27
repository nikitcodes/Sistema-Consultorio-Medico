package pe.edu.pucp.vizvall.bl.impl.reporte;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.pdf.JRPdfExporter;
import net.sf.jasperreports.pdf.SimplePdfExporterConfiguration;
import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.reporte.ReporteBL;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.impl.report.ReporteDAOImpl;
import pe.edu.pucp.vizvall.dao.reporte.ReporteDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.reporte.ItemReporteVenta;
import pe.edu.pucp.vizvall.model.reporte.ReporteFinanciero;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReporteBLImpl implements ReporteBL {
    private final ReporteDAO reportedao = new ReporteDAOImpl();

    private static final String RECURSO = "reporte financiero";
    private static final String RUTA_JASPER = "/reports/reporte_financiero.jasper";
    private static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static volatile JasperReport reporteCompilado;

    @Override
    public ReporteFinanciero generarReporteFinanciero(LocalDate fechaInicio, LocalDate fechaFin) {
        Validacion.rangoFechas(fechaInicio, fechaFin);

        try {
            ReporteFinanciero reporte = new ReporteFinanciero(null, fechaInicio, fechaFin);
            List<ItemReporteVenta> items = reportedao.listarVentas(fechaInicio, fechaFin);

            reporte.setItems(items);

            return reporte;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "generar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public byte[] generarReporteFinancieroPdf(LocalDate fechaInicio, LocalDate fechaFin, double metaDiaria) {
        ReporteFinanciero reporte = generarReporteFinanciero(fechaInicio, fechaFin);
        return exportarReporteAPdf(reporte, metaDiaria);
    }

    public byte[] exportarReporteAPdf(ReporteFinanciero reporte, double metaDiaria) {
        double metaEfectiva = metaDiaria > 0 ? metaDiaria : 2000.0;
        List<ItemReporteVenta> items = reporte.getItems() != null
                ? reporte.getItems()
                : Collections.emptyList();

        double ventasTotales = reporte.calcularVentasTotales();
        double gananciaNeta = reporte.calcularGananciaTotalvizvall();
        double costoOperativoTotal = Math.max(0.0, ventasTotales - gananciaNeta);
        double margenPorcentaje = ventasTotales > 0 ? (gananciaNeta / ventasTotales) * 100.0 : 0.0;

        StringBuilder sbEsp = new StringBuilder();
        reporte.calcularVentasPorEspecialidad().forEach((esp, monto) ->
                sbEsp.append(String.format(java.util.Locale.US, "• %s:  S/ %,.2f\n", esp, monto)));
        if (sbEsp.length() == 0) sbEsp.append("Sin ventas registradas en el periodo.");

        StringBuilder sbTipo = new StringBuilder();
        reporte.calcularGananciaPorTipoServicio().forEach((tipo, monto) ->
                sbTipo.append(String.format(java.util.Locale.US, "• %s:  S/ %,.2f\n", tipo.getDescripcion(), monto)));
        if (sbTipo.length() == 0) sbTipo.append("Sin ganancias registradas en el periodo.");

        String notaEjecutiva = String.format(
                java.util.Locale.US,
                "Durante el periodo %s al %s se registraron %d transacciones por un total facturado de S/ %,.2f " +
                "y una ganancia neta de S/ %,.2f (margen neto de %.1f%%). Cumplimiento frente a la meta diaria de S/ %,.2f: %.1f%%.",
                reporte.getFechaInicio().format(FMT_FECHA),
                reporte.getFechaFin().format(FMT_FECHA),
                items.size(),
                ventasTotales,
                gananciaNeta,
                margenPorcentaje,
                metaEfectiva,
                reporte.calcularCumplimientoMetaDiaria(metaEfectiva)
        );

        Map<String, Object> params = new HashMap<>();
        params.put("titulo", reporte.getTituloReporte());
        params.put("periodo", reporte.getFechaInicio().format(FMT_FECHA) + " al " + reporte.getFechaFin().format(FMT_FECHA));
        params.put("fechaGeneracion", new Date());
        params.put("totalTransacciones", items.size());
        params.put("ventasTotales", ventasTotales);
        params.put("costoOperativoTotal", costoOperativoTotal);
        params.put("gananciaNeta", gananciaNeta);
        params.put("margenPorcentaje", margenPorcentaje);
        params.put("metaDiaria", metaEfectiva);
        params.put("cumplimientoMeta", reporte.calcularCumplimientoMetaDiaria(metaEfectiva));
        params.put("desgloseEspecialidad", sbEsp.toString().trim());
        params.put("desgloseTipoServicio", sbTipo.toString().trim());
        params.put("resumenEjecutivo", notaEjecutiva);

        try {
            JasperReport jasperReport = obtenerReporteCompilado();
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(items);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource);

            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            JRPdfExporter exporter = new JRPdfExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(salida));

            SimplePdfExporterConfiguration config = new SimplePdfExporterConfiguration();
            config.setMetadataTitle(reporte.getTituloReporte());
            config.setMetadataAuthor("Centro Médico Vizvall");
            config.setMetadataSubject("Reporte Financiero de Ventas (" + reporte.getFechaInicio() + " al " + reporte.getFechaFin() + ")");
            exporter.setConfiguration(config);

            exporter.exportReport();
            return salida.toByteArray();
        } catch (JRException e) {
            throw new RuntimeException("No se pudo generar el PDF del reporte financiero: " + e.getMessage(), e);
        }
    }

    private static JasperReport obtenerReporteCompilado() throws JRException {
        JasperReport local = reporteCompilado;
        if (local == null) {
            synchronized (ReporteBLImpl.class) {
                local = reporteCompilado;
                if (local == null) {
                    InputStream jasperStream = ReporteBLImpl.class.getResourceAsStream(RUTA_JASPER);
                    if (jasperStream == null) {
                        throw new JRException("No se encontró el reporte compilado en el classpath: " + RUTA_JASPER);
                    }
                    local = (JasperReport) JRLoader.loadObject(jasperStream);
                    reporteCompilado = local;
                }
            }
        }
        return local;
    }
}
