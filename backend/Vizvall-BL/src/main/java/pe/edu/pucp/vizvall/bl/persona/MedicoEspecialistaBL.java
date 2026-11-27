package pe.edu.pucp.vizvall.bl.persona;

import pe.edu.pucp.vizvall.model.enums.EspecialidadMedica;
import pe.edu.pucp.vizvall.model.persona.MedicoEspecialista;
import pe.edu.pucp.vizvall.model.persona.MedicoGeneral;

import java.sql.SQLException;
import java.util.List;

public interface MedicoEspecialistaBL {
    List<MedicoEspecialista> listarTodos()  ;
    void insertar(MedicoEspecialista medico)  ;
    MedicoEspecialista obtenerPorId(int id);
    void actualizar(MedicoEspecialista medico);
    void eliminar(int id);

    List<MedicoEspecialista> listarPorEspecialidad(EspecialidadMedica especialidad);}