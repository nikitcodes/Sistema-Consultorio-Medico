package pe.edu.pucp.vizvall.model.servicio;

import pe.edu.pucp.vizvall.model.enums.*;
import pe.edu.pucp.vizvall.model.persona.*;



public class ConsultaMedica extends ServicioMedico {
    private EspecialidadMedica especialidad;

    private Medico medicoAsignado;

    private double porcentajeRetencionCentro; // ej. 0.30 (30% para vizvall)
    public ConsultaMedica(){super();};

    public ConsultaMedica(int idServicio, String codigo, String nombre, double precioBase,
                          EspecialidadMedica especialidad, Medico medicoAsignado, double porcentajeRetencionCentro) {
        super(idServicio, codigo, nombre, precioBase, TipoServicio.CONSULTA_MEDICA);
        this.especialidad = especialidad;
        this.medicoAsignado = medicoAsignado;
        this.porcentajeRetencionCentro = Math.min(1.0, Math.max(0.10, porcentajeRetencionCentro));
    }



    public EspecialidadMedica getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(EspecialidadMedica especialidad) {
        this.especialidad = especialidad;
    }

    public Medico getMedicoAsignado() {
        return medicoAsignado;
    }

    public void setMedicoAsignado(Medico medicoAsignado) {
        this.medicoAsignado = medicoAsignado;
    }

    public double getPorcentajeRetencionCentro() {
        return porcentajeRetencionCentro;
    }

    public void setPorcentajeRetencionCentro(double porcentajeRetencionCentro) {
        this.porcentajeRetencionCentro = porcentajeRetencionCentro;
    }
}
