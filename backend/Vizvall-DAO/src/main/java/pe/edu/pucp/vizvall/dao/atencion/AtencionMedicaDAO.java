package pe.edu.pucp.vizvall.dao.atencion;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.atencion.AtencionMedica;

import java.sql.SQLException;
import java.util.List;

public interface AtencionMedicaDAO {
    List<AtencionMedica> listar(boolean esValido) throws SQLException;
    AtencionMedica encontrarPorID(Integer id,boolean esValido) throws SQLException;
    void insertar(AtencionMedica modelo) throws SQLException;
    void actualizar(AtencionMedica modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;
    List<AtencionMedica> listarPorIdHistoria(int id,boolean esValido) throws SQLException;
}
