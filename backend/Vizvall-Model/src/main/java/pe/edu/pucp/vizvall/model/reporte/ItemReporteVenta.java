
package pe.edu.pucp.vizvall.model.reporte;

import pe.edu.pucp.vizvall.model.enums.*;

import java.time.LocalDate;



public class ItemReporteVenta {
    private String codigoTransaccion;

    private String nombreServicio;
    private TipoServicio tipoServicio;
    private String especialidad;
    private double montoFacturado;
    private double gananciaCentroMedico;
    private double costoOperativoOPagoMedico;
    private LocalDate fecha;
    public ItemReporteVenta(String codigoTransaccion, String nombreServicio, TipoServicio tipoServicio,
                           String especialidad, double montoFacturado, double gananciaCentroMedico,
                           double costoOperativoOPagoMedico, LocalDate fecha) {
        this.codigoTransaccion = codigoTransaccion;
        this.nombreServicio = nombreServicio;
        this.tipoServicio = tipoServicio;
        this.especialidad = especialidad;
        this.montoFacturado = montoFacturado;
        this.gananciaCentroMedico = gananciaCentroMedico;
        this.costoOperativoOPagoMedico = costoOperativoOPagoMedico;
        this.fecha = fecha != null ? fecha : LocalDate.now();
    }




    public String getCodigoTransaccion() {
        return codigoTransaccion;
    }

    public void setCodigoTransaccion(String codigoTransaccion) {
        this.codigoTransaccion = codigoTransaccion;
    }

    public String getNombreServicio() {
        return nombreServicio;
    }

    public void setNombreServicio(String nombreServicio) {
        this.nombreServicio = nombreServicio;
    }

    public TipoServicio getTipoServicio() {
        return tipoServicio;
    }

    public void setTipoServicio(TipoServicio tipoServicio) {
        this.tipoServicio = tipoServicio;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public double getMontoFacturado() {
        return montoFacturado;
    }

    public void setMontoFacturado(double montoFacturado) {
        this.montoFacturado = montoFacturado;
    }

    public double getGananciaCentroMedico() {
        return gananciaCentroMedico;
    }

    public void setGananciaCentroMedico(double gananciaCentroMedico) {
        this.gananciaCentroMedico = gananciaCentroMedico;
    }

    public double getCostoOperativoOPagoMedico() {
        return costoOperativoOPagoMedico;
    }

    public void setCostoOperativoOPagoMedico(double costoOperativoOPagoMedico) {
        this.costoOperativoOPagoMedico = costoOperativoOPagoMedico;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

}
