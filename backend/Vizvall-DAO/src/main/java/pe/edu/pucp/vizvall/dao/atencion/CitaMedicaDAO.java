package pe.edu.pucp.vizvall.dao.atencion;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.atencion.CitaMedica;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface CitaMedicaDAO extends DAO<CitaMedica, Integer> {
    List<CitaMedica> listar() throws SQLException;
    CitaMedica encontrarPorID(Integer id) throws SQLException;
    void insertar(CitaMedica modelo) throws SQLException;
    void actualizar(CitaMedica modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;



    CitaMedica obtenerProximaConfirmadaPorPaciente(int idPaciente, LocalDate fecha, LocalTime hora) throws SQLException;
    List<CitaMedica> listarPorPaciente(int idPaciente) throws SQLException;

    CitaMedica obtenerPorIdYPaciente(int idCita, int idPaciente) throws SQLException;

    CitaMedica bloquearPorPaciente(int idCita, int idPaciente) throws SQLException;

    CitaMedica obtenerPorPagoId(int idPago) throws SQLException;
}
