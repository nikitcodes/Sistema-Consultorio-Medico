
package pe.edu.pucp.vizvall.model.persona;


import pe.edu.pucp.vizvall.model.enums.TipoPersona;
import java.time.LocalDate;
import java.time.Period;


public abstract class Persona {
    private int id;
    private String dni;
    private String nombres;
    private String apellidos;
    private String telefono;
    private String correo;
    private LocalDate fechaNacimiento;
    private TipoPersona tipoPersona;

    public Persona(){

    }

    public Persona(int id, String dni, String nombres, String apellidos, String telefono, String correo, TipoPersona tipoPersona,LocalDate fechaNacimiento) {

        this.id = id;
        this.dni = dni;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.telefono = telefono != null ? telefono : "";
        this.correo = correo != null ? correo : "";
        this.fechaNacimiento=fechaNacimiento;
        this.tipoPersona = tipoPersona;

    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public TipoPersona getTipoPersona() {
        return tipoPersona;
    }

    public void setTipoPersona(TipoPersona tipoPersona) {
        this.tipoPersona = tipoPersona;
    }


}
