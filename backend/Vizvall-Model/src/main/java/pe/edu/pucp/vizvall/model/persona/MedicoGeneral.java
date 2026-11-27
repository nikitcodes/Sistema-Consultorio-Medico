
package pe.edu.pucp.vizvall.model.persona;

import pe.edu.pucp.vizvall.model.enums.*;
import pe.edu.pucp.vizvall.model.servicio.*;

import java.time.LocalDate;


public class MedicoGeneral extends Medico {
    private double bonoPorEcografia;

    private int cantidadEcografiasMes;

    public MedicoGeneral(int id, String dni, String nombres, String apellidos, String telefono, String correo,
                         TipoPersona tipoPersona, String codigoEmpleado, double sueldoBase, LocalDate fechaIngreso, String cmp,EspecialidadMedica especialidad,
                         double bonoPorEcografia,LocalDate fechaNac) {
        super(id, dni, nombres, apellidos, telefono, correo, tipoPersona, codigoEmpleado, sueldoBase, fechaIngreso, cmp,especialidad,fechaNac);
        this.bonoPorEcografia = Math.max(0.0, bonoPorEcografia);
        this.cantidadEcografiasMes = 0;

    }

    public MedicoGeneral(){
        super();
    }


    public double getBonoPorEcografia() {
        return bonoPorEcografia;
    }

    public void setBonoPorEcografia(double bonoPorEcografia) {
        this.bonoPorEcografia = Math.max(0.0, bonoPorEcografia);
    }

    public int getCantidadEcografiasMes() {
        return cantidadEcografiasMes;
    }

    public void setCantidadEcografiasMes(int cantidadEcografiasMes) {
        this.cantidadEcografiasMes = cantidadEcografiasMes;
    }
}
