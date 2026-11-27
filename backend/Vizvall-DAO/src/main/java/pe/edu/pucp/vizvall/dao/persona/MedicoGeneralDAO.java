package pe.edu.pucp.vizvall.dao.persona;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.enums.EspecialidadMedica;
import pe.edu.pucp.vizvall.model.persona.MedicoGeneral;
import java.sql.SQLException;
import java.util.List;

public interface MedicoGeneralDAO  {
    List<MedicoGeneral> listar(boolean esValido) throws SQLException;
    MedicoGeneral encontrarPorID(Integer id,boolean esValido) throws SQLException;
    void insertar(MedicoGeneral modelo) throws SQLException;
    void actualizar(MedicoGeneral modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;


    List<MedicoGeneral> listarPorEspecialidad(EspecialidadMedica especialidad, boolean esValido) throws SQLException;
}