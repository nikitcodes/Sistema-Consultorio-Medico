
package pe.edu.pucp.vizvall.model.persona;

import pe.edu.pucp.vizvall.model.enums.*;
import pe.edu.pucp.vizvall.model.servicio.*;

import java.time.LocalDate;



public class MedicoEspecialista extends Medico {

    private boolean esFreelance;
    private double porcentajeHonorario;
    private double honorariosAcumuladosMes;

    public MedicoEspecialista(int id, String dni, String nombres, String apellidos, String telefono, String correo,
                              TipoPersona tipoPersona, String codigoEmpleado, double sueldoBase, LocalDate fechaIngreso, String cmp,
                              EspecialidadMedica especialidad, boolean esFreelance, double porcentajeHonorario,LocalDate fechaNac) {
        super(id, dni, nombres, apellidos, telefono, correo, tipoPersona,codigoEmpleado, sueldoBase, fechaIngreso, cmp,especialidad, fechaNac);

        this.esFreelance = esFreelance;
        this.porcentajeHonorario = Math.min(1.0, Math.max(0.0, porcentajeHonorario));
        this.honorariosAcumuladosMes = 0.0;

    }

    // Construtor vacio
    public MedicoEspecialista() {
        super();
    }


    public boolean getEsFreelance() {
        return esFreelance;
    }

    public void setEsFreelance(boolean esFreelance) {
        this.esFreelance = esFreelance;
    }

    public double getPorcentajeHonorario() {
        return porcentajeHonorario;
    }

    public void setPorcentajeHonorario(double porcentajeHonorario) {
        this.porcentajeHonorario = Math.min(1.0, Math.max(0.0, porcentajeHonorario));
    }

    public double getHonorariosAcumuladosMes() {
        return honorariosAcumuladosMes;
    }

    public void setHonorariosAcumuladosMes(double honorariosAcumuladosMes) {
        this.honorariosAcumuladosMes = honorariosAcumuladosMes;
    }


}
