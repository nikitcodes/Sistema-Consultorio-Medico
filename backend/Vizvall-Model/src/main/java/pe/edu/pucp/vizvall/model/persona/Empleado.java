
package pe.edu.pucp.vizvall.model.persona;

import pe.edu.pucp.vizvall.model.enums.TipoPersona;

import java.time.LocalDate;



public abstract class Empleado extends Persona {
    private String codigoEmpleado;
    private double sueldoBase;
    private LocalDate fechaIngreso;

    public Empleado(int id, String dni, String nombres, String apellidos, String telefono, String correo,
                    TipoPersona tipoPersona, String codigoEmpleado, double sueldoBase, LocalDate fechaIngreso, LocalDate fechaNac ) {
        super(id, dni, nombres, apellidos, telefono, correo, tipoPersona, fechaNac);
        this.codigoEmpleado = codigoEmpleado;
        this.sueldoBase = Math.max(0.0, sueldoBase);
        this.fechaIngreso = fechaIngreso != null ? fechaIngreso : LocalDate.now();
    }

    //Contructor vacio

    public Empleado() {
        super(); // Llama a Persona()
    }



    public String getCodigoEmpleado() {
        return codigoEmpleado;
    }

    public void setCodigoEmpleado(String codigoEmpleado) {
        this.codigoEmpleado = codigoEmpleado;
    }

    public double getSueldoBase() {
        return sueldoBase;
    }

    public void setSueldoBase(double sueldoBase) {
        this.sueldoBase = Math.max(0.0, sueldoBase);
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }
}
