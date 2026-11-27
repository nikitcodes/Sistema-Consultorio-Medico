package pe.edu.pucp.vizvall.bl.persona;

import pe.edu.pucp.vizvall.model.persona.Paciente;

import java.util.List;

public interface PacienteBL {
    public List<Paciente> listarPacientes() ;
    public void insertar(Paciente paciente) ;
    Paciente obtenerPorId(int id);
    void eliminar(int id);
    void actualizar(Paciente paciente);
}
