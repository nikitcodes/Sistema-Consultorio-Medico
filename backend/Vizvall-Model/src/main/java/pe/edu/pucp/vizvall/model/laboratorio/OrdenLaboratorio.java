
package pe.edu.pucp.vizvall.model.laboratorio;

import pe.edu.pucp.vizvall.model.atencion.AtencionMedica;
import pe.edu.pucp.vizvall.model.enums.*;
import pe.edu.pucp.vizvall.model.persona.*;
import pe.edu.pucp.vizvall.model.servicio.*;


import java.time.LocalDateTime;



public class OrdenLaboratorio {
    private int idOrden;
    private String codigoOrden;
    private Paciente paciente;
    private Medico medicoSolicitante;
    private ExamenLaboratorio examen;
    private EstadoMuestra estadoMuestra;
    private String rutaPdfResultado;
    private LocalDateTime fechaTomaMuestra;
    private LocalDateTime fechaResultado;
    private boolean entregadoImpreso;

    private AtencionMedica atencionMedica;

    public OrdenLaboratorio(){};

    public OrdenLaboratorio(int idOrden, String codigoOrden, Paciente paciente, Medico medicoSolicitante, ExamenLaboratorio examen) {
        this.idOrden = idOrden;
        this.codigoOrden = codigoOrden;
        this.paciente = paciente;
        this.medicoSolicitante = medicoSolicitante;
        this.examen = examen;
        this.estadoMuestra = EstadoMuestra.PENDIENTE_TOMA;
        this.fechaTomaMuestra = null;
        this.entregadoImpreso = false;

    }

    public void enviarAMuestreoExterno() {
        this.estadoMuestra = EstadoMuestra.ENVIADA_A_LABORATORIO;
    }








    public int getIdOrden() {
        return idOrden;
    }

    public void setIdOrden(int idOrden) {
        this.idOrden = idOrden;
    }

    public String getCodigoOrden() {
        return codigoOrden;
    }

    public void setCodigoOrden(String codigoOrden) {
        this.codigoOrden = codigoOrden;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Medico getMedicoSolicitante() {
        return medicoSolicitante;
    }

    public void setMedicoSolicitante(Medico medicoSolicitante) {
        this.medicoSolicitante = medicoSolicitante;
    }

    public ExamenLaboratorio getExamen() {
        return examen;
    }

    public void setExamen(ExamenLaboratorio examen) {
        this.examen = examen;
    }

    public EstadoMuestra getEstadoMuestra() {
        return estadoMuestra;
    }

    public void setEstadoMuestra(EstadoMuestra estadoMuestra) {
        this.estadoMuestra = estadoMuestra;
    }

    public String getRutaPdfResultado() {
        return rutaPdfResultado;
    }

    public void setRutaPdfResultado(String rutaPdfResultado) {
        this.rutaPdfResultado = rutaPdfResultado;
    }

    public LocalDateTime getFechaTomaMuestra() {
        return fechaTomaMuestra;
    }

    public void setFechaTomaMuestra(LocalDateTime fechaTomaMuestra) {
        this.fechaTomaMuestra = fechaTomaMuestra;
    }

    public LocalDateTime getFechaResultado() {
        return fechaResultado;
    }

    public void setFechaResultado(LocalDateTime fechaResultado) {
        this.fechaResultado = fechaResultado;
    }

    public boolean isEntregadoImpreso() {
        return entregadoImpreso;
    }

    public void setEntregadoImpreso(boolean entregadoImpreso) {
        this.entregadoImpreso = entregadoImpreso;
    }

    public AtencionMedica getAtencionMedica() {
        return atencionMedica;
    }

    public void setAtencionMedica(AtencionMedica atencionMedica) {
        this.atencionMedica = atencionMedica;
    }


}
