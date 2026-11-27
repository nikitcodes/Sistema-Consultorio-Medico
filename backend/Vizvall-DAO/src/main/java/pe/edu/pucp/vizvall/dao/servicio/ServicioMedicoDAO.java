package pe.edu.pucp.vizvall.dao.servicio;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.servicio.ServicioMedico;

import java.sql.SQLException;
import java.util.Collection;
import java.util.List;

public interface ServicioMedicoDAO {
    void insertar(ServicioMedico modelo) throws SQLException;
    void actualizar(ServicioMedico modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;
    void listarTodos(Collection<? extends ServicioMedico> destinos) throws SQLException;
    void listarUno(ServicioMedico destino) throws SQLException;
}
