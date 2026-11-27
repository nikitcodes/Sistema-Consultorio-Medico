
package pe.edu.pucp.vizvall.model.atencion;



import pe.edu.pucp.vizvall.model.enums.*;
import pe.edu.pucp.vizvall.model.pago.*;
import pe.edu.pucp.vizvall.model.persona.*;
import pe.edu.pucp.vizvall.model.servicio.*;

import java.time.LocalDate;
import java.time.LocalTime;



public class CitaMedica {
    private int idCita;
    private String codigoCita;
    private Paciente paciente;
    private Medico medico;
    private ServicioMedico servicioMedico;
    private LocalDate fechaCita;
    private LocalTime horaCita;
    private EstadoCita estadoCita;
    private Pago pago;

    // Reserva online 24/7 realizada del horario
    private String observaciones;

    public CitaMedica(){
    };

    public CitaMedica(Pago pago,int idCita, String codigoCita, Paciente paciente, Medico medico,
                      ServicioMedico servicioMedico, LocalDate fechaCita, LocalTime horaCita) {
        this.idCita = idCita;
        this.codigoCita = codigoCita;
        this.paciente = paciente;
        this.medico = medico;
        this.servicioMedico = servicioMedico;
        this.fechaCita = fechaCita;
        this.horaCita = horaCita;
        this.estadoCita = EstadoCita.PENDIENTE;
        this.observaciones = "Cita registrada en sistema";
        this.pago = pago;
    }



    public int getIdCita() {
        return idCita;
    }

    public void setIdCita(int idCita) {
        this.idCita = idCita;
    }

    public String getCodigoCita() {
        return codigoCita;
    }

    public void setCodigoCita(String codigoCita) {
        this.codigoCita = codigoCita;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Medico getMedico() {
        return medico;
    }

    public void setMedico(Medico medico) {
        this.medico = medico;
    }

    public ServicioMedico getServicioMedico() {
        return servicioMedico;
    }

    public void setServicioMedico(ServicioMedico servicioMedico) {
        this.servicioMedico = servicioMedico;
    }

    public LocalDate getFechaCita() {
        return fechaCita;
    }

    public void setFechaCita(LocalDate fechaCita) {
        this.fechaCita = fechaCita;
    }

    public LocalTime getHoraCita() {
        return horaCita;
    }

    public void setHoraCita(LocalTime horaCita) {
        this.horaCita = horaCita;
    }

    public EstadoCita getEstadoCita() {
        return estadoCita;
    }

    public void setEstadoCita(EstadoCita estadoCita) {
        this.estadoCita = estadoCita;
    }

    public Pago getPago() {
        return pago;
    }

    public void setPago(Pago pago) {
        this.pago = pago;
    }


    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }


}
