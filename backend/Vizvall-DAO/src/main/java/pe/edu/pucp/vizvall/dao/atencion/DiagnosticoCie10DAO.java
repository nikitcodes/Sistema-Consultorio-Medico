package pe.edu.pucp.vizvall.dao.atencion;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.atencion.DiagnosticoCie10;

import java.sql.SQLException;
import java.util.List;

public interface DiagnosticoCie10DAO extends DAO<DiagnosticoCie10, Integer> {
    List<DiagnosticoCie10> listar() throws SQLException;
    DiagnosticoCie10 encontrarPorID(Integer id) throws SQLException;
    void insertar(DiagnosticoCie10 modelo) throws SQLException;
    void actualizar(DiagnosticoCie10 modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;
}