
package pe.edu.pucp.vizvall.model.atencion;

import pe.edu.pucp.vizvall.model.persona.Paciente;
import pe.edu.pucp.vizvall.model.persona.PersonalEnfermeria;

import java.time.LocalDateTime;



public class Triaje {
    private int idTriaje;
    private double pesoKg;
    private double tallaMetros;
    private String presionArterial;
    private double temperaturaCelsius;
    private int frecuenciaCardiacaLpm;
    private LocalDateTime fechaHora;
    private PersonalEnfermeria enfermeroResponsable;

    private Paciente paciente;

    public Triaje(){};

    public Triaje(int idTriaje, double pesoKg, double tallaMetros, String presionArterial,
                  double temperaturaCelsius, int frecuenciaCardiacaLpm, PersonalEnfermeria enfermeroResponsable,Paciente paciente) {


        this.idTriaje=idTriaje;
        this.pesoKg = pesoKg;
        this.tallaMetros = tallaMetros;
        this.presionArterial = presionArterial;
        this.temperaturaCelsius = temperaturaCelsius;
        this.frecuenciaCardiacaLpm = frecuenciaCardiacaLpm;
        this.enfermeroResponsable = enfermeroResponsable;
        this.fechaHora = LocalDateTime.now();
        this.paciente=paciente;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }





    public int getIdTriaje() {
        return idTriaje;
    }

    public void setIdTriaje(int idTriaje) {
        this.idTriaje = idTriaje;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        this.pesoKg = pesoKg;
    }

    public double getTallaMetros() {
        return tallaMetros;
    }

    public void setTallaMetros(double tallaMetros) {
        this.tallaMetros = tallaMetros;
    }

    public String getPresionArterial() {
        return presionArterial;
    }

    public void setPresionArterial(String presionArterial) {
        this.presionArterial = presionArterial;
    }

    public double getTemperaturaCelsius() {
        return temperaturaCelsius;
    }

    public void setTemperaturaCelsius(double temperaturaCelsius) {
        this.temperaturaCelsius = temperaturaCelsius;
    }

    public int getFrecuenciaCardiacaLpm() {
        return frecuenciaCardiacaLpm;
    }

    public void setFrecuenciaCardiacaLpm(int frecuenciaCardiacaLpm) {
        this.frecuenciaCardiacaLpm = frecuenciaCardiacaLpm;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public PersonalEnfermeria getEnfermeroResponsable() {
        return enfermeroResponsable;
    }

    public void setEnfermeroResponsable(PersonalEnfermeria enfermeroResponsable) {
        this.enfermeroResponsable = enfermeroResponsable;
    }

}
