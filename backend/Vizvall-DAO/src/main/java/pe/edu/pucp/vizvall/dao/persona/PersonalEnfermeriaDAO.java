package pe.edu.pucp.vizvall.dao.persona;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.persona.PersonalEnfermeria;

import java.sql.SQLException;
import java.util.List;

public interface PersonalEnfermeriaDAO extends DAO<PersonalEnfermeria, Integer> {
    List<PersonalEnfermeria> listar() throws SQLException;
    PersonalEnfermeria encontrarPorID(Integer id) throws SQLException;
    void insertar(PersonalEnfermeria modelo) throws SQLException;
    void actualizar(PersonalEnfermeria modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;
}