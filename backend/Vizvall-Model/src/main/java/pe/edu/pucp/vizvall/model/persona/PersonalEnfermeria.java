
package pe.edu.pucp.vizvall.model.persona;

import pe.edu.pucp.vizvall.model.atencion.*;
import pe.edu.pucp.vizvall.model.enums.TipoPersona;

import java.time.LocalDate;



public class PersonalEnfermeria extends Empleado {
    private String colegiaturaCEP; // Colegio de Enfermeros del Perú
    private String turnoAsignado;

    public PersonalEnfermeria(){super();};

    public PersonalEnfermeria(int id, String dni, String nombres, String apellidos, String telefono, String correo,
                              TipoPersona tipoPersona, String codigoEmpleado, double sueldoBase, LocalDate fechaIngreso,
                              String colegiaturaCEP, String turnoAsignado, LocalDate fechaNac) {
        super(id, dni, nombres, apellidos, telefono, correo, tipoPersona, codigoEmpleado, sueldoBase, fechaIngreso,fechaNac);
        this.colegiaturaCEP = colegiaturaCEP;
        this.turnoAsignado = turnoAsignado != null ? turnoAsignado : "Mañana";
    }


    public String getColegiaturaCEP() {
        return colegiaturaCEP;
    }

    public void setColegiaturaCEP(String colegiaturaCEP) {
        this.colegiaturaCEP = colegiaturaCEP;
    }

    public String getTurnoAsignado() {
        return turnoAsignado;
    }

    public void setTurnoAsignado(String turnoAsignado) {
        this.turnoAsignado = turnoAsignado;
    }
}
