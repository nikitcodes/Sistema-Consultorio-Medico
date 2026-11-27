package pe.edu.pucp.vizvall.model.servicio;

import pe.edu.pucp.vizvall.model.enums.*;
import pe.edu.pucp.vizvall.model.persona.*;


public class ProcedimientoEcografia extends ServicioMedico {
    private String regionAnatomica; // "Abdominal", "Pélvica", "Tiroidea", "Obstétrica"
    private double costoInsumosEcografo; // Gel, papel térmico
    private double bonificacionMedico;
    private MedicoGeneral medicoOperador;


    public ProcedimientoEcografia(){super();}

    public ProcedimientoEcografia(int idServicio, String codigo, String nombre, double precioBase,
                                  String regionAnatomica, double costoInsumosEcografo, double bonificacionMedico,
                                  MedicoGeneral medicoOperador) {
        super(idServicio, codigo, nombre, precioBase, TipoServicio.ECOGRAFIA);
        this.regionAnatomica = regionAnatomica;
        this.costoInsumosEcografo = Math.max(0.0, costoInsumosEcografo);
        this.bonificacionMedico = Math.max(0.0, bonificacionMedico);
        this.medicoOperador = medicoOperador;
    }


    public String getRegionAnatomica() {
        return regionAnatomica;
    }

    public void setRegionAnatomica(String regionAnatomica) {
        this.regionAnatomica = regionAnatomica;
    }

    public double getCostoInsumosEcografo() {
        return costoInsumosEcografo;
    }

    public void setCostoInsumosEcografo(double costoInsumosEcografo) {
        this.costoInsumosEcografo = Math.max(0.0, costoInsumosEcografo);
    }

    public double getBonificacionMedico() {
        return bonificacionMedico;
    }

    public void setBonificacionMedico(double bonificacionMedico) {
        this.bonificacionMedico = Math.max(0.0, bonificacionMedico);
    }

    public MedicoGeneral getMedicoOperador() {
        return medicoOperador;
    }

    public void setMedicoOperador(MedicoGeneral medicoOperador) {
        this.medicoOperador = medicoOperador;
    }
}
