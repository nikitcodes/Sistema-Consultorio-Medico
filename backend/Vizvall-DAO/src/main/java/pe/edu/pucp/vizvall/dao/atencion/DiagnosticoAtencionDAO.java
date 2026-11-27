package pe.edu.pucp.vizvall.dao.atencion;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.atencion.DiagnosticoAtencion;

import java.sql.SQLException;
import java.util.List;

public interface DiagnosticoAtencionDAO extends DAO<DiagnosticoAtencion,Integer> {
    List<DiagnosticoAtencion> listarPorAtencion(int idAtencion) throws SQLException;
}
