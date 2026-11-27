package pe.edu.pucp.vizvall.dao.servicio;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.servicio.ProcedimientoCardiovascular;

import java.sql.SQLException;
import java.util.List;


public interface ProcedimientoCardiovascularDAO extends DAO<ProcedimientoCardiovascular, Integer> {
    List<ProcedimientoCardiovascular> listar() throws SQLException;
    ProcedimientoCardiovascular encontrarPorID(Integer id) throws SQLException;
    void insertar(ProcedimientoCardiovascular modelo) throws SQLException;
    void actualizar(ProcedimientoCardiovascular modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;
}