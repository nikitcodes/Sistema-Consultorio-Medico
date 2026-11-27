
package pe.edu.pucp.vizvall.model.persona;

import pe.edu.pucp.vizvall.model.enums.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class Paciente extends Persona   {
    private String contactoEmergencia;




    public Paciente(){
        super();
    }

    public Paciente(int id, String dni, String nombres, String apellidos, String telefono, String correo,
                    TipoPersona tipoPersona, String contactoEmergencia, LocalDate fechaNac) {
        super(id, dni, nombres, apellidos, telefono, correo,tipoPersona ,fechaNac);
        this.contactoEmergencia = contactoEmergencia != null ? contactoEmergencia : "No registrado";



    }




    public String getContactoEmergencia() {
        return contactoEmergencia;
    }

    public void setContactoEmergencia(String contactoEmergencia) {
        this.contactoEmergencia = contactoEmergencia;
    }


}
