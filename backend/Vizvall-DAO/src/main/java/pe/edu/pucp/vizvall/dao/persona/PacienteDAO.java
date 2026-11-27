package pe.edu.pucp.vizvall.dao.persona;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.persona.*;

import java.sql.SQLException;
import java.util.List;

public interface PacienteDAO extends DAO<Paciente,Integer> {
    List<Paciente> listar() throws SQLException;
    Paciente encontrarPorID(Integer id) throws SQLException;
    void insertar(Paciente modelo) throws SQLException;
    void actualizar(Paciente modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;
}
