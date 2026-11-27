package pe.edu.pucp.vizvall.dao.servicio;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.servicio.ProcedimientoEcografia;

import java.sql.SQLException;
import java.util.List;

public interface ProcedimientoEcografiaDAO extends DAO<ProcedimientoEcografia, Integer> {
    List<ProcedimientoEcografia> listar() throws SQLException;
    ProcedimientoEcografia encontrarPorID(Integer id) throws SQLException;
    void insertar(ProcedimientoEcografia modelo) throws SQLException;
    void actualizar(ProcedimientoEcografia modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;
}