package pe.edu.pucp.vizvall.dao.persona;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.enums.EspecialidadMedica;
import pe.edu.pucp.vizvall.model.persona.MedicoEspecialista;
import java.sql.SQLException;
import java.util.List;

public interface MedicoEspecialistaDAO {
    List<MedicoEspecialista> listar(boolean esValido) throws SQLException;
    MedicoEspecialista encontrarPorID(Integer id,boolean esValido) throws SQLException;
    void insertar(MedicoEspecialista modelo) throws SQLException;
    void actualizar(MedicoEspecialista modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;


    List<MedicoEspecialista> listarPorEspecialidad(EspecialidadMedica especialidad, boolean esValido) throws SQLException;
}