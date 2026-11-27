package pe.edu.pucp.vizvall.dao.persona;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.persona.PersonalAdministrativo;

import java.sql.SQLException;
import java.util.List;

public interface PersonalAdministrativoDAO extends DAO<PersonalAdministrativo, Integer> {

    List<PersonalAdministrativo> listar() throws SQLException;
    PersonalAdministrativo encontrarPorID(Integer id) throws SQLException;
    void insertar(PersonalAdministrativo personalAdministrativo) throws SQLException;
    void actualizar(PersonalAdministrativo personalAdministrativo) throws SQLException;
    void eliminar(Integer id) throws SQLException;

}
