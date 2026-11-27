package pe.edu.pucp.vizvall.dao.persona;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.persona.Medico;
import java.sql.SQLException;
import java.util.Collection;

public interface MedicoDAO  {
    void listarTodos(Collection<? extends Medico> destinos,boolean esValido) throws SQLException;
    void listarUno(Medico destino,boolean esValido) throws SQLException;
    public void insertar(Medico modelo) throws SQLException;
    public void actualizar(Medico modelo) throws SQLException;
    public void eliminar(Integer id) throws SQLException;
}