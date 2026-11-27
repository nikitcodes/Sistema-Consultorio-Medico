package pe.edu.pucp.vizvall.dao.persona;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.persona.*;

import java.sql.SQLException;
import java.util.Collection;
import java.util.List;

public interface PersonaDAO {
    void insertar(Persona modelo) throws SQLException;
    void actualizar(Persona modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;
    void llenarPersona(Collection<? extends Persona> destinos) throws SQLException;
    void cargar(int id, Persona destino) throws SQLException;
    boolean existePorDni(String dni, int excluirId) throws SQLException;
}
