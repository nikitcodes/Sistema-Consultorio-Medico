package pe.edu.pucp.vizvall.dao.laboratorio;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.laboratorio.LaboratorioExterno;

import java.sql.SQLException;
import java.util.List;

public interface LaboratorioExternoDAO extends DAO<LaboratorioExterno, Integer> {
    List<LaboratorioExterno> listar() throws SQLException;
    LaboratorioExterno encontrarPorID(Integer id) throws SQLException;
    void insertar(LaboratorioExterno laboratorioExterno) throws SQLException;
    void actualizar(LaboratorioExterno laboratorioExterno) throws SQLException;
    void eliminar(Integer id) throws SQLException;
}
