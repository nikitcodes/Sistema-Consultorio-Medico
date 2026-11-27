package pe.edu.pucp.vizvall.dao.servicio;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.servicio.ExamenLaboratorio;

import java.sql.SQLException;
import java.util.List;

public interface ExamenLaboratorioDAO extends DAO<ExamenLaboratorio, Integer> {
    List<ExamenLaboratorio> listar() throws SQLException;
    ExamenLaboratorio encontrarPorID(Integer id) throws SQLException;
    void insertar(ExamenLaboratorio modelo) throws SQLException;
    void actualizar(ExamenLaboratorio modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;
}