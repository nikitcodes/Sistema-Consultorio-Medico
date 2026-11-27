
package pe.edu.pucp.vizvall.model.persona;

import pe.edu.pucp.vizvall.model.enums.*;

import java.time.LocalDate;



public class PersonalAdministrativo extends Empleado {
    private CargoAdministrativo cargo;

    private double bonificacionGestion;
    public PersonalAdministrativo(){};

    public PersonalAdministrativo(int id, String dni, String nombres, String apellidos, String telefono, String correo,
                                  TipoPersona tipoPersona, String codigoEmpleado, double sueldoBase, LocalDate fechaIngreso,
                                  CargoAdministrativo cargo, double bonificacionGestion, LocalDate fechaNac) {
        super(id, dni, nombres, apellidos, telefono, correo, tipoPersona,codigoEmpleado, sueldoBase, fechaIngreso,fechaNac);
        this.cargo = cargo;
        this.bonificacionGestion = Math.max(0.0, bonificacionGestion);
    }



    public CargoAdministrativo getCargo() {
        return cargo;
    }

    public void setCargo(CargoAdministrativo cargo) {
        this.cargo = cargo;
    }

    public double getBonificacionGestion() {
        return bonificacionGestion;
    }

    public void setBonificacionGestion(double bonificacionGestion) {
        this.bonificacionGestion = bonificacionGestion;
    }
}
