package pe.edu.pucp.vizvall.dao.atencion;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.atencion.Receta;

import java.sql.SQLException;
import java.util.List;

public interface RecetaDAO {
    List<Receta> listar(boolean esValido) throws SQLException;
    Receta encontrarPorID(Integer id,boolean esValido) throws SQLException;
    void insertar(Receta modelo) throws SQLException;
    void actualizar(Receta modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;
    public List<Receta> listarPorAtencion(int id,boolean esValido) throws SQLException;
}
