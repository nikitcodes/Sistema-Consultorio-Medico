package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import pe.edu.pucp.vizvall.bl.impl.reporte.ReporteBLImpl;
import pe.edu.pucp.vizvall.bl.reporte.ReporteBL;
import pe.edu.pucp.vizvall.model.reporte.ReporteFinanciero;


@Path("reportes")
@Produces(MediaType.APPLICATION_JSON)
public class ReporteRS {

    private final ReporteBL bl = new ReporteBLImpl();

    @GET
    @Path("financiero")
    public Response financiero(@QueryParam("inicio") String inicio,
                               @QueryParam("fin") String fin) {
        LocalDate fi, ff;
        try {
            fi = LocalDate.parse(inicio);   // formato yyyy-MM-dd
            ff = LocalDate.parse(fin);
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "Fechas inválidas, use yyyy-MM-dd")).build();
        }
        if (fi.isAfter(ff)) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "La fecha de inicio es posterior a la de fin")).build();
        }
        ReporteFinanciero r = bl.generarReporteFinanciero(fi, ff);
        if (r == null) return Response.status(Response.Status.NOT_FOUND).build(); // sin datos
        return Response.ok(armar(r)).build();
    }

    // Exportación del reporte financiero en PDF (JasperReports)
    // GET .../webresources/reportes/financiero/pdf?inicio=2026-11-01&fin=2026-11-08&metaDiaria=2000
    @GET
    @Path("financiero/pdf")
    @Produces("application/pdf")
    public Response financieroPdf(@QueryParam("inicio") String inicio,
                                  @QueryParam("fin") String fin,
                                  @QueryParam("metaDiaria") @DefaultValue("2000") double metaDiaria) {
        LocalDate fi, ff;
        try {
            fi = LocalDate.parse(inicio);
            ff = LocalDate.parse(fin);
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(Map.of("error", "Fechas inválidas, use yyyy-MM-dd")).build();
        }
        if (fi.isAfter(ff)) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(Map.of("error", "La fecha de inicio es posterior a la de fin")).build();
        }
        try {
            byte[] pdfBytes = bl.generarReporteFinancieroPdf(fi, ff, metaDiaria);
            String filename = "reporte-financiero-" + fi + "-" + ff + ".pdf";
            return Response.ok(pdfBytes, "application/pdf")
                    .header("Content-Disposition", "attachment; filename=\"" + filename + "\"")
                    .build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(Map.of("error", e.getMessage())).build();
        }
    }

    // Rentabilidad del día actual: mismo reporte con rango hoy-hoy
    @GET
    @Path("rentabilidad-hoy")
    public Response rentabilidadHoy() {
        LocalDate hoy = LocalDate.now();
        ReporteFinanciero r = bl.generarReporteFinanciero(hoy, hoy);
        if (r == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(armar(r)).build();
    }

    private Map<String, Object> armar(ReporteFinanciero r) {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("titulo", r.getTituloReporte());
        json.put("fechaInicio", r.getFechaInicio().toString());
        json.put("fechaFin", r.getFechaFin().toString());
        json.put("ventasTotales", r.calcularVentasTotales());
        json.put("gananciaNeta", r.calcularGananciaTotalvizvall());
        json.put("cumplimientoMetaDiaria", r.calcularCumplimientoMetaDiaria(2000.0));
        json.put("ventasPorEspecialidad", r.calcularVentasPorEspecialidad());
        // la clave del mapa es un enum -> la paso a texto
        Map<String, Double> porTipo = new LinkedHashMap<>();
        r.calcularGananciaPorTipoServicio().forEach((t, m) -> porTipo.put(t.getDescripcion(), m));
        json.put("gananciaPorTipoServicio", porTipo);
        json.put("resumenEjecutivo", r.generarResumenEjecutivo());
        json.put("items", r.getItems());
        return json;
    }
}
