package pe.edu.pucp.vizvall.dao.persona;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.persona.Empleado;
import java.sql.SQLException;
import java.util.Collection;

public interface EmpleadoDAO {
    void llenarEmpleados(Collection<? extends Empleado> destinos) throws SQLException;
    void listarUno(Empleado destino) throws SQLException;
    boolean existePorCodigoEmpleado(String codigoEmpleado, int excluirId) throws SQLException;
    void insertar(Empleado modelo) throws SQLException;
    void actualizar(Empleado modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;
}