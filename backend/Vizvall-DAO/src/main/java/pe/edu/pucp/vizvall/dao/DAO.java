package pe.edu.pucp.vizvall.dao;

import java.sql.SQLException;
import java.util.List;

public interface DAO <T, ID> {
    List<T> listar() throws SQLException;
    T encontrarPorID(ID id) throws SQLException;
    void insertar(T modelo) throws SQLException;
    void actualizar(T modelo) throws SQLException;
    void eliminar(ID id) throws SQLException;
}
