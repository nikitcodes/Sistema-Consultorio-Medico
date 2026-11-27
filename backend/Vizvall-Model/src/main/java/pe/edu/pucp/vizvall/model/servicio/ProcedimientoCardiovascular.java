package pe.edu.pucp.vizvall.model.servicio;

import pe.edu.pucp.vizvall.model.enums.*;
import pe.edu.pucp.vizvall.model.persona.*;



public class ProcedimientoCardiovascular extends ServicioMedico {
    private String tipoCuracion;
    private double costoInsumosEspeciales;
    private double honorarioCirujano;
    private MedicoEspecialista cirujanoResponsable;

    public ProcedimientoCardiovascular(){super();}

    public ProcedimientoCardiovascular(int idServicio, String codigo, String nombre, double precioBase,
                                       String tipoCuracion, double costoInsumosEspeciales, double honorarioCirujano,
                                       MedicoEspecialista cirujanoResponsable) {
        super(idServicio, codigo, nombre, precioBase, TipoServicio.PROCEDIMIENTO_CARDIOVASCULAR);
        this.tipoCuracion = tipoCuracion;
        this.costoInsumosEspeciales = Math.max(0.0, costoInsumosEspeciales);
        this.honorarioCirujano = Math.max(0.0, honorarioCirujano);
        this.cirujanoResponsable = cirujanoResponsable;
    }


    public String getTipoCuracion() {
        return tipoCuracion;
    }

    public void setTipoCuracion(String tipoCuracion) {
        this.tipoCuracion = tipoCuracion;
    }

    public double getCostoInsumosEspeciales() {
        return costoInsumosEspeciales;
    }

    public void setCostoInsumosEspeciales(double costoInsumosEspeciales) {
        this.costoInsumosEspeciales = Math.max(0.0, costoInsumosEspeciales);
    }

    public double getHonorarioCirujano() {
        return honorarioCirujano;
    }

    public void setHonorarioCirujano(double honorarioCirujano) {
        this.honorarioCirujano = Math.max(0.0, honorarioCirujano);
    }

    public MedicoEspecialista getCirujanoResponsable() {
        return cirujanoResponsable;
    }

    public void setCirujanoResponsable(MedicoEspecialista cirujanoResponsable) {
        this.cirujanoResponsable = cirujanoResponsable;
    }
}
