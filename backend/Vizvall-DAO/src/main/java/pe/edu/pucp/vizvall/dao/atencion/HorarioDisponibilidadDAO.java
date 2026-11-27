package pe.edu.pucp.vizvall.dao.atencion;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.atencion.HorarioDisponibilidad;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface HorarioDisponibilidadDAO {
    List<HorarioDisponibilidad> listar(boolean esValido) throws SQLException;
    HorarioDisponibilidad encontrarPorID(Integer id,boolean esValido) throws SQLException;
    void insertar(HorarioDisponibilidad modelo) throws SQLException;
    void actualizar(HorarioDisponibilidad modelo) throws SQLException;
    void eliminar(Integer id) throws SQLException;
    HorarioDisponibilidad buscarSolape(int idMedico, LocalDate fecha, LocalTime horaInicio,
                                       LocalTime horaFin, int excluirId,boolean esValido) throws SQLException;

    List<HorarioDisponibilidad> listarPorIdMedico(int id, boolean b) throws SQLException;
    List<HorarioDisponibilidad> listarDisponiblesPorMedicoYFecha(int idMedico, LocalDate fecha, boolean esValido) throws SQLException;


    HorarioDisponibilidad bloquearPorId(int idHorario, boolean cargarMedico) throws SQLException;
    void liberar(int idHorario) throws SQLException;
}