package pe.edu.pucp.vizvall.model.atencion;



import pe.edu.pucp.vizvall.model.persona.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class Receta {
    private int idReceta;
    private LocalDate fechaEmision;//agrego atributo de fecha a la receta
    private List<MedicamentoRecetado> receta;

    private AtencionMedica atencion;

    public Receta(){
        this.receta=new ArrayList<>();
    }

    public Receta(int idReceta,  AtencionMedica atencion) {
        this.idReceta = idReceta;
        this.fechaEmision = LocalDate.now();
        this.receta = new ArrayList<>();
        this.atencion = atencion;
    }

    //cambio de nombre anadirMedicamento a agregarMedicamento

    public void setFechaEmision(LocalDate fechaEmision) {
        this.fechaEmision = fechaEmision;
    }


    public Paciente getPaciente() {
        if (this.atencion != null && this.atencion.getCitaAsociada() != null) {
            return this.atencion.getCitaAsociada().getPaciente();
        } else {
            return null;
        }
    }

    public Medico getMedico() {
        if (this.atencion != null && this.atencion.getCitaAsociada() != null) {
            return this.atencion.getCitaAsociada().getMedico();
        } else {
            return null;
        }
    }

    public void setIdReceta(int idReceta) {
        this.idReceta = idReceta;
    }

    public int getIdReceta() {
        return idReceta;
    }


    public LocalDate getFechaEmision() {
        return fechaEmision;
    }


    public List<MedicamentoRecetado> getReceta() {
        return receta;
    }

    public void agregarMedicamento(MedicamentoRecetado medicamento) {
        this.receta.add(medicamento);
    }


    public AtencionMedica getAtencion() {
        return atencion;
    }

    public void setAtencion(AtencionMedica atencion) {
        this.atencion = atencion;
    }

    public void setReceta(List<MedicamentoRecetado> receta) {
        this.receta = receta != null ? receta : new ArrayList<>();
    }


}
