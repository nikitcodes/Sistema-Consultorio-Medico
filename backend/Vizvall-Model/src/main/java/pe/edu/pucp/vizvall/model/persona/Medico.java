
package pe.edu.pucp.vizvall.model.persona;

import pe.edu.pucp.vizvall.model.atencion.*;
import pe.edu.pucp.vizvall.model.enums.*;
import pe.edu.pucp.vizvall.model.servicio.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;

import java.util.List;


public abstract class Medico extends Empleado {
    private String cmp; // Colegio Médico del Perú

    protected EspecialidadMedica especialidad;

    private List<HorarioDisponibilidad> disponibilidades;

    public Medico(int id, String dni, String nombres, String apellidos, String telefono, String correo,
                  TipoPersona tipoPersona, String codigoEmpleado, double sueldoBase, LocalDate fechaIngreso,
                  String cmp,EspecialidadMedica especialidad
                 , LocalDate fechaNac) {
        super(id, dni, nombres, apellidos, telefono, correo, tipoPersona,codigoEmpleado, sueldoBase, fechaIngreso, fechaNac);
        this.cmp = cmp;
        this.especialidad = especialidad;
        this.disponibilidades = new ArrayList<>();
    }

    //Constructor vacio
    public Medico () {

        super();
        this.disponibilidades=new ArrayList<>();
    }

    public String getCmp() {
        return cmp;
    }

    public void setCmp(String cmp) {
        this.cmp = cmp;
    }

    public EspecialidadMedica getEspecialidades() {
        return especialidad;
    }

    public EspecialidadMedica getEspecialidad() {
        return especialidad;
    }

    public void setDisponibilidades(List<HorarioDisponibilidad> disponibilidades) {
        this.disponibilidades = disponibilidades;
    }

    public List<HorarioDisponibilidad> getDisponibilidades() {
        return disponibilidades;
    }

    public void setEspecialidad(EspecialidadMedica especialidad) {
        this.especialidad = especialidad;
    }
}
