package pe.edu.pucp.vizvall.dao.atencion;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.atencion.HistoriaClinica;

import java.sql.SQLException;
import java.util.List;

public interface HistoriaClinicaDAO {
    List<HistoriaClinica> listar(boolean esValido) throws SQLException;
    HistoriaClinica encontrarPorID(Integer id,boolean esValido) throws SQLException;
    void insertar(HistoriaClinica modelo) throws SQLException;
    void actualizar(HistoriaClinica modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;

    HistoriaClinica encontrarPorPaciente(int idPaciente, boolean esValido) throws SQLException;
}