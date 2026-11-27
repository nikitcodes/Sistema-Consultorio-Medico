package pe.edu.pucp.vizvall.dao.atencion;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.atencion.Medicamento;

import java.sql.SQLException;
import java.util.List;

public interface MedicamentoDAO extends DAO<Medicamento, Integer> {
    List<Medicamento> listar() throws SQLException;
    Medicamento encontrarPorID(Integer id) throws SQLException;
    void insertar(Medicamento modelo) throws SQLException;
    void actualizar(Medicamento modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;
}
