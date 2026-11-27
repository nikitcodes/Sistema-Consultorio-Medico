package pe.edu.pucp.vizvall.dao.atencion;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.atencion.Triaje;

import java.sql.SQLException;
import java.util.List;

public interface TriajeDAO extends DAO<Triaje, Integer> {
    List<Triaje> listar() throws SQLException;
    Triaje encontrarPorID(Integer id) throws SQLException;
    void insertar(Triaje modelo) throws SQLException;
    void actualizar(Triaje modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;
}