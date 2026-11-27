package pe.edu.pucp.vizvall.dao.impl.atencion;

import pe.edu.pucp.vizvall.dao.atencion.HorarioDisponibilidadDAO;
import pe.edu.pucp.vizvall.dao.impl.persona.MedicoDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.MedicoEspecialistaDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.MedicoGeneralDAOImpl;
import pe.edu.pucp.vizvall.dao.persona.MedicoDAO;
import pe.edu.pucp.vizvall.dao.persona.MedicoEspecialistaDAO;
import pe.edu.pucp.vizvall.dao.persona.MedicoGeneralDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.HorarioDisponibilidad;
import pe.edu.pucp.vizvall.model.persona.Medico;
import pe.edu.pucp.vizvall.model.persona.MedicoEspecialista;
import pe.edu.pucp.vizvall.model.persona.MedicoGeneral;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class HorarioDisponibilidadDAOImpl implements HorarioDisponibilidadDAO {

    private void llenar(ResultSet rs, HorarioDisponibilidad h,boolean esValido) throws SQLException {
        h.setIdHorario(rs.getInt("id"));
        int idMed = rs.getInt("medico_id");
        if(esValido){
            MedicoEspecialistaDAO medicoEspecialistaDAO=new MedicoEspecialistaDAOImpl();
            MedicoEspecialista mde=medicoEspecialistaDAO.encontrarPorID(idMed,!esValido);
            if(mde==null){
                MedicoGeneralDAO medicoGeneralDAO=new MedicoGeneralDAOImpl();
                MedicoGeneral mdg=medicoGeneralDAO.encontrarPorID(idMed,!esValido);
                h.setMedico(mdg);
            }   else{
                h.setMedico(mde);
            }
        }


        h.setFecha(rs.getObject("fecha", LocalDate.class));
        h.setHoraInicio(rs.getObject("hora_inicio", LocalTime.class));
        h.setHoraFin(rs.getObject("hora_fin", LocalTime.class));
        h.setEstaReservado(rs.getBoolean("esta_reservado"));
    }

    @Override
    public List<HorarioDisponibilidad> listar(boolean esValido) throws SQLException {
        String sql = "{call sp_horario_disponibilidad_listar()}";
        Connection con = TransactionContext.getConnection();
        List<HorarioDisponibilidad> lista = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                HorarioDisponibilidad h = new HorarioDisponibilidad();
                llenar(rs, h,esValido);
                lista.add(h);
            }
        }
        return lista;
    }

    @Override
    public HorarioDisponibilidad encontrarPorID(Integer id,boolean esValido) throws SQLException {
        String sql = "{call sp_horario_disponibilidad_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        HorarioDisponibilidad h = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    h = new HorarioDisponibilidad();
                    llenar(rs, h,esValido);
                }
            }
        }
        return h;
    }

    @Override
    public List<HorarioDisponibilidad> listarPorIdMedico(int id,boolean esValido) throws SQLException {
        String sql = "{call sp_horario_disponibilidad_listar_por_medico(?)}";
        Connection con = TransactionContext.getConnection();
        List<HorarioDisponibilidad> lista = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1,id);
            try(ResultSet rs = cs.executeQuery()){
                while (rs.next()) {
                    HorarioDisponibilidad h = new HorarioDisponibilidad();
                    llenar(rs, h, esValido);
                    lista.add(h);
                }
            }
        }
        return lista;
    }

    @Override
    public void insertar(HorarioDisponibilidad modelo) throws SQLException {
        String sql = "{call sp_horario_disponibilidad_insertar(?,?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getMedico().getId());
            cs.setObject(2, modelo.getFecha());
            cs.setObject(3, modelo.getHoraInicio());
            cs.setObject(4, modelo.getHoraFin());
            cs.setBoolean(5, modelo.getEstaReservado());
            cs.registerOutParameter(6, Types.INTEGER);
            cs.execute();
            modelo.setIdHorario(cs.getInt(6));
        }
    }

    @Override
    public void actualizar(HorarioDisponibilidad modelo) throws SQLException {
        String sql = "{call sp_horario_disponibilidad_modificar(?,?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdHorario());
            cs.setInt(2, modelo.getMedico().getId());
            cs.setObject(3, modelo.getFecha());
            cs.setObject(4, modelo.getHoraInicio());
            cs.setObject(5, modelo.getHoraFin());
            cs.setBoolean(6, modelo.getEstaReservado());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_horario_disponibilidad_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
    }

    @Override
    public HorarioDisponibilidad buscarSolape(int idMedico, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, int excluirId,boolean esValido) throws SQLException {
        String sql = "{call sp_horario_disponibilidad_buscar_solape(?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        HorarioDisponibilidad h = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idMedico);
            cs.setObject(2, fecha);
            cs.setObject(3, horaInicio);
            cs.setObject(4, horaFin);
            cs.setInt(5, excluirId);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    h = new HorarioDisponibilidad();
                    llenar(rs, h,esValido);
                }
            }
        }
        return h;
    }

    @Override
    public List<HorarioDisponibilidad> listarDisponiblesPorMedicoYFecha(
            int idMedico,
            LocalDate fecha,
            boolean esValido
    ) throws SQLException {

        String sql =
                "{call sp_horario_disponibilidad_listar_por_medico_fecha(?,?)}";

        Connection con = TransactionContext.getConnection();
        List<HorarioDisponibilidad> horarios = new ArrayList<>();

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idMedico);
            cs.setObject(2, fecha);

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    HorarioDisponibilidad horario =
                            new HorarioDisponibilidad();

                    llenar(rs, horario, esValido);
                    horarios.add(horario);
                }
            }
        }

        return horarios;
    }

    @Override
    public HorarioDisponibilidad bloquearPorId(
            int idHorario,
            boolean cargarMedico
    ) throws SQLException {

        String sql =
                "{call sp_horario_disponibilidad_bloquear_por_id(?)}";

        Connection con = TransactionContext.getConnection();

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idHorario);

            try (ResultSet rs = cs.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                HorarioDisponibilidad horario =
                        new HorarioDisponibilidad();

                llenar(rs, horario, cargarMedico);

                return horario;
            }
        }
    }

    @Override
    public void liberar(int idHorario) throws SQLException {

        String sql =
                "{call sp_horario_disponibilidad_liberar(?)}";

        Connection con = TransactionContext.getConnection();

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idHorario);
            cs.execute();
        }
    }
}
