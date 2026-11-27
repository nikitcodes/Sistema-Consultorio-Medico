
package pe.edu.pucp.vizvall.model.atencion;



import pe.edu.pucp.vizvall.model.enums.AntecedenteMedico;
import pe.edu.pucp.vizvall.model.persona.*;

import java.time.LocalDate;
import java.util.ArrayList;

import java.util.List;



public class HistoriaClinica {
    private int idHistoriaClinica;
    private Paciente paciente;
    private LocalDate fechaApertura;

    private List<AtencionMedica> atenciones;

    private AntecedenteMedico antecedente;

    public HistoriaClinica(){
        this.atenciones=new ArrayList<>();
    };

    public HistoriaClinica(int idHistoriaClinica, Paciente paciente) {
        this.idHistoriaClinica = idHistoriaClinica;
        this.paciente = paciente;
        this.fechaApertura = LocalDate.now();
        this.atenciones = new ArrayList<>();
    }


    public void setAtenciones(List<AtencionMedica> atenciones) {
        this.atenciones = atenciones;
    }




    public AntecedenteMedico getAntecedente() {
        return antecedente;
    }

    public void setAntecedente(AntecedenteMedico antecedente) {
        this.antecedente = antecedente;
    }



    public int getIdHistoriaClinica() {
        return idHistoriaClinica;
    }

    public void setIdHistoriaClinica(int idHistoriaClinica) {
        this.idHistoriaClinica = idHistoriaClinica;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public LocalDate getFechaApertura() {
        return fechaApertura;
    }

    public void setFechaApertura(LocalDate fechaApertura) {
        this.fechaApertura = fechaApertura;
    }

    public List<AtencionMedica> getAtenciones() {
        return atenciones;
    }



}
