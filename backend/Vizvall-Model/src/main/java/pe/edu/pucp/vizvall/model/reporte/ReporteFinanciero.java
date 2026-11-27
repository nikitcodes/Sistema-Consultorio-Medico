
package pe.edu.pucp.vizvall.model.reporte;

import pe.edu.pucp.vizvall.model.enums.*;

import java.time.LocalDate;
import java.util.ArrayList;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class ReporteFinanciero   {
    private String tituloReporte;

    private LocalDate fechaInicio;

    private LocalDate fechaFin;
    private List<ItemReporteVenta> items;
    public ReporteFinanciero(String tituloReporte, LocalDate fechaInicio, LocalDate fechaFin) {
        this.tituloReporte = tituloReporte != null ? tituloReporte : "Reporte Financiero de Ventas";
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.items = new ArrayList<>();
    }

    public void agregarItemVenta(ItemReporteVenta item) {
        if (item != null) {
            this.items.add(item);
        }
    }

    public double calcularVentasTotales() {
        double total = 0.0;
        for (ItemReporteVenta item : items) {
            total += item.getMontoFacturado();
        }
        return total;
    }

    public double calcularGananciaTotalvizvall() {
        double ganancia = 0.0;
        for (ItemReporteVenta item : items) {
            ganancia += item.getGananciaCentroMedico();
        }
        return ganancia;
    }

    public Map<String, Double> calcularVentasPorEspecialidad() {
        Map<String, Double> mapa = new HashMap<>();
        for (ItemReporteVenta item : items) {
            mapa.put(item.getEspecialidad(), mapa.getOrDefault(item.getEspecialidad(), 0.0) + item.getMontoFacturado());
        }
        return mapa;
    }

    public Map<TipoServicio, Double> calcularGananciaPorTipoServicio() {
        Map<TipoServicio, Double> mapa = new HashMap<>();
        for (ItemReporteVenta item : items) {
            mapa.put(item.getTipoServicio(), mapa.getOrDefault(item.getTipoServicio(), 0.0) + item.getGananciaCentroMedico());
        }
        return mapa;
    }

    public double calcularCumplimientoMetaDiaria(double metaDiariaSoles) {
        if (metaDiariaSoles <= 0) return 100.0;
        return (calcularVentasTotales() / metaDiariaSoles) * 100.0;
    }

    public String getTituloReporte() {
        return tituloReporte;
    }

    public void setTituloReporte(String tituloReporte) {
        this.tituloReporte = tituloReporte;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String generarReporteTexto() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================================================\n");
        sb.append("                CENTRO MÉDICO vizvall - REPORTE DE VENTAS               \n");
        sb.append("========================================================================\n");
        sb.append("Título: ").append(tituloReporte).append("\n");
        sb.append("Periodo: ").append(fechaInicio).append(" al ").append(fechaFin).append("\n");
        sb.append("Total Transacciones: ").append(items.size()).append("\n");
        sb.append("------------------------------------------------------------------------\n");
        sb.append(String.format("%-10s | %-24s | %-16s | %-10s | %-10s\n", "CÓDIGO", "SERVICIO", "ÁREA/ESP.", "TOTAL"));
        sb.append("------------------------------------------------------------------------\n");
        for (ItemReporteVenta item : items) {
            sb.append(String.format("%-10s | %-24s | %-16s | S/. %7.2f | S/. %7.2f \n",
                    item.getCodigoTransaccion(),
                    recortar(item.getNombreServicio(), 24),
                    recortar(item.getEspecialidad(), 16),
                    item.getMontoFacturado(),
                    item.getGananciaCentroMedico()));
        }
        sb.append("========================================================================\n");
        sb.append(String.format("VENTA BRUTA TOTAL:        S/. %10.2f\n", calcularVentasTotales()));
        sb.append(String.format("GANANCIA NETA vizvall:     S/. %10.2f (%.1f%% del total)\n",
                calcularGananciaTotalvizvall(),
                calcularVentasTotales() > 0 ? (calcularGananciaTotalvizvall() / calcularVentasTotales()) * 100.0 : 0.0));
        sb.append("========================================================================\n");
        return sb.toString();
    }


    public String generarResumenEjecutivo() {
        StringBuilder sb = new StringBuilder();
        double totalVenta = calcularVentasTotales();
        double metaDiaria = 2000.0; // Meta proyectada en la entrevista
        sb.append("--- RESUMEN EJECUTIVO PARA GERENCIA ---\n");
        sb.append(String.format("• Venta Total: S/. %.2f (Meta Diaria S/. %.2f -> Cumplimiento: %.1f%%)\n",
                totalVenta, metaDiaria, calcularCumplimientoMetaDiaria(metaDiaria)));
        sb.append(String.format("• Ganancia Neta vizvall: S/. %.2f\n", calcularGananciaTotalvizvall()));
        sb.append("• Desglose de Ventas por Especialidad:\n");
        calcularVentasPorEspecialidad().forEach((esp, monto) ->
                sb.append(String.format("   - %s: S/. %.2f\n", esp, monto)));
        sb.append("• Desglose de Ganancia Neta por Tipo de Servicio:\n");
        calcularGananciaPorTipoServicio().forEach((tipo, monto) ->
                sb.append(String.format("   - %s: S/. %.2f\n", tipo.getDescripcion(), monto)));
        return sb.toString();
    }

    private String recortar(String texto, int maxLen) {
        if (texto.length() <= maxLen) return texto;
        return texto.substring(0, maxLen - 3) + "...";
    }

    public void setItems(List<ItemReporteVenta> items) {
        this.items = items;
    }

    public List<ItemReporteVenta> getItems() {
        return items;
    }
}
