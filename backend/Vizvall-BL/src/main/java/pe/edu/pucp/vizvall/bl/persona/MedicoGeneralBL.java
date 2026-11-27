package pe.edu.pucp.vizvall.bl.persona;

import pe.edu.pucp.vizvall.model.enums.EspecialidadMedica;
import pe.edu.pucp.vizvall.model.persona.MedicoGeneral;

import java.util.List;

public interface MedicoGeneralBL {
    List<MedicoGeneral> listarTodos() ;
    void insertar(MedicoGeneral medico)  ;
    MedicoGeneral obtenerPorId(int id);
    void actualizar(MedicoGeneral medico);
    void eliminar(int id);

    List<MedicoGeneral> listarPorEspecialidad(EspecialidadMedica especialidad);
}