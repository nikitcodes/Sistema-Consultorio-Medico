package pe.edu.pucp.vizvall.dao.impl.atencion;

import pe.edu.pucp.vizvall.dao.atencion.CitaMedicaDAO;
import pe.edu.pucp.vizvall.dao.impl.pago.PagoDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.MedicoEspecialistaDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.MedicoGeneralDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.PacienteDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.servicio.ConsultaMedicaDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.servicio.ExamenLaboratorioDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.servicio.ProcedimientoCardiovascularDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.servicio.ProcedimientoEcografiaDAOImpl;
import pe.edu.pucp.vizvall.dao.pago.PagoDAO;
import pe.edu.pucp.vizvall.dao.persona.MedicoEspecialistaDAO;
import pe.edu.pucp.vizvall.dao.persona.MedicoGeneralDAO;
import pe.edu.pucp.vizvall.dao.persona.PacienteDAO;
import pe.edu.pucp.vizvall.dao.servicio.ConsultaMedicaDAO;
import pe.edu.pucp.vizvall.dao.servicio.ExamenLaboratorioDAO;
import pe.edu.pucp.vizvall.dao.servicio.ProcedimientoCardiovascularDAO;
import pe.edu.pucp.vizvall.dao.servicio.ProcedimientoEcografiaDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.CitaMedica;
import pe.edu.pucp.vizvall.model.enums.EstadoCita;
import pe.edu.pucp.vizvall.model.pago.Pago;
import pe.edu.pucp.vizvall.model.persona.Medico;
import pe.edu.pucp.vizvall.model.persona.MedicoEspecialista;
import pe.edu.pucp.vizvall.model.persona.MedicoGeneral;
import pe.edu.pucp.vizvall.model.servicio.ConsultaMedica;
import pe.edu.pucp.vizvall.model.servicio.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class CitaMedicaDAOImpl implements CitaMedicaDAO {
    private MedicoEspecialistaDAO medicoespecialistadao=new MedicoEspecialistaDAOImpl();
    private MedicoGeneralDAO medicogeneraldao =new MedicoGeneralDAOImpl();
    private PacienteDAO pacienteDAO=new PacienteDAOImpl();
    private ConsultaMedicaDAO consultamedicadao=new ConsultaMedicaDAOImpl();
    private ExamenLaboratorioDAO examenLaboratorioDAO=new ExamenLaboratorioDAOImpl();
    private ProcedimientoEcografiaDAO procedimientoEcografiaDAO=new ProcedimientoEcografiaDAOImpl();
    private ProcedimientoCardiovascularDAO procedimientoCardiovascularDao=new ProcedimientoCardiovascularDAOImpl();
    private PagoDAO pagoDAO=new PagoDAOImpl();
    public void llenar(ResultSet rs, CitaMedica cita) throws SQLException {
        cita.setIdCita(rs.getInt("id"));
        cita.setCodigoCita(rs.getString("codigo_cita"));
        cita.setPaciente(pacienteDAO.encontrarPorID(rs.getInt("paciente_id")));
        int idMed=rs.getInt("medico_id");


        MedicoEspecialista mde=medicoespecialistadao.encontrarPorID(idMed,true);
        if(mde==null){
            MedicoGeneral mdg=medicogeneraldao.encontrarPorID(idMed,true);
            cita.setMedico(mdg);
        }   else{
            cita.setMedico(mde);
        }






        int idServicio = rs.getInt("servicio_medico_id");

        ConsultaMedica cm = consultamedicadao.encontrarPorID(idServicio);
        if (cm == null) {
            ExamenLaboratorio el = examenLaboratorioDAO.encontrarPorID(idServicio);
            if (el == null) {
                ProcedimientoCardiovascular pc = procedimientoCardiovascularDao.encontrarPorID(idServicio);
                if (pc == null) {
                    ProcedimientoEcografia pe = procedimientoEcografiaDAO.encontrarPorID(idServicio);
                    cita.setServicioMedico(pe);
                } else {
                    cita.setServicioMedico(pc);
                }
            } else {
                cita.setServicioMedico(el);
            }
        } else {
            cita.setServicioMedico(cm);
        }



        cita.setFechaCita(rs.getObject("fecha_cita", LocalDate.class));
        cita.setHoraCita(rs.getObject("hora_cita", LocalTime.class));
        cita.setEstadoCita(EstadoCita.valueOf(rs.getString("estado_cita")));
        int pagoId = rs.getInt("pago_id");

        Pago pago =pagoDAO.encontrarPorID(pagoId);
        cita.setPago(pago);



        cita.setObservaciones(rs.getString("observaciones"));
    }

    @Override
    public List<CitaMedica> listar() throws SQLException {
        String sql = "{call sp_cita_medica_listar()}";
        Connection con = TransactionContext.getConnection();
        List<CitaMedica> citas = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                CitaMedica cita = new CitaMedica();
                llenar(rs, cita);
                citas.add(cita);
            }
        }
        return citas;

    }

    @Override
    public CitaMedica encontrarPorID(Integer id) throws SQLException {
        String sql = "{call sp_cita_medica_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        CitaMedica cita = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    cita = new CitaMedica();
                    llenar(rs, cita);
                }
            }
        }
        return cita;

    }

    @Override
    public void insertar(CitaMedica modelo) throws SQLException {
        String sql = "{call sp_cita_medica_insertar(?,?,?,?,?,?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, modelo.getCodigoCita());
            cs.setInt(2, modelo.getPaciente().getId());
            cs.setInt(3, modelo.getMedico().getId());
            cs.setInt(4, modelo.getServicioMedico().getIdServicio());
            cs.setObject(5, modelo.getFechaCita());
            cs.setObject(6, modelo.getHoraCita());
            cs.setString(7, modelo.getEstadoCita().name());
            if (modelo.getPago() != null) {
                cs.setInt(8, modelo.getPago().getIdPago());
            } else {
                cs.setNull(8, Types.INTEGER);
            }
            cs.setString(9, modelo.getObservaciones());
            cs.registerOutParameter(10, Types.INTEGER);
            cs.execute();
            modelo.setIdCita(cs.getInt(10));
        }
    }

    @Override
    public void actualizar(CitaMedica modelo) throws SQLException {
        String sql = "{call sp_cita_medica_modificar(?,?,?,?,?,?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdCita());
            cs.setString(2, modelo.getCodigoCita());
            cs.setInt(3, modelo.getPaciente().getId());
            cs.setInt(4, modelo.getMedico().getId());
            cs.setInt(5, modelo.getServicioMedico().getIdServicio());
            cs.setObject(6, modelo.getFechaCita());
            cs.setObject(7, modelo.getHoraCita());
            cs.setString(8, modelo.getEstadoCita().name());
            if (modelo.getPago() != null) {
                cs.setInt(9, modelo.getPago().getIdPago());
            } else {
                cs.setNull(9, Types.INTEGER);
            }
            cs.setString(10, modelo.getObservaciones());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_cita_medica_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
    }

    @Override
    public CitaMedica obtenerProximaConfirmadaPorPaciente(int idPaciente, LocalDate fecha, LocalTime hora)
            throws SQLException {
        String sql = "{call sp_cita_medica_obtener_proxima_confirmada_por_paciente(?,?,?)}";
        Connection con = TransactionContext.getConnection();
        CitaMedica cita = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idPaciente);
            cs.setObject(2, fecha);
            cs.setObject(3, hora);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    cita = new CitaMedica();
                    llenar(rs, cita);
                }
            }
        }
        return cita;
    }

    @Override
    public List<CitaMedica> listarPorPaciente(int idPaciente)
            throws SQLException {

        String sql = "{call sp_cita_medica_listar_por_paciente(?)}";

        Connection con = TransactionContext.getConnection();
        List<CitaMedica> citas = new ArrayList<>();

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idPaciente);

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    CitaMedica cita = new CitaMedica();

                    llenar(rs, cita);
                    citas.add(cita);
                }
            }
        }

        return citas;
    }

    @Override
    public CitaMedica obtenerPorIdYPaciente(
            int idCita,
            int idPaciente
    ) throws SQLException {

        String sql =
                "{call sp_cita_medica_obtener_por_id_y_paciente(?,?)}";

        Connection con = TransactionContext.getConnection();
        CitaMedica cita = null;

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idCita);
            cs.setInt(2, idPaciente);

            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    cita = new CitaMedica();
                    llenar(rs, cita);
                }
            }
        }

        return cita;
    }

    @Override
    public CitaMedica bloquearPorPaciente(
            int idCita,
            int idPaciente
    ) throws SQLException {

        String sql =
                "{call sp_cita_medica_bloquear_por_paciente(?,?)}";

        Connection con = TransactionContext.getConnection();

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idCita);
            cs.setInt(2, idPaciente);

            try (ResultSet rs = cs.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                CitaMedica cita = new CitaMedica();
                llenar(rs, cita);

                return cita;
            }
        }
    }

    @Override
    public CitaMedica obtenerPorPagoId(int idPago) throws SQLException {
        String sql = "SELECT id, codigo_cita, paciente_id, medico_id, servicio_medico_id, " +
                     "fecha_cita, hora_cita, estado_cita, pago_id, observaciones " +
                     "FROM cita_medica WHERE pago_id = ? LIMIT 1";
        Connection con = TransactionContext.getConnection();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idPago);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                CitaMedica cita = new CitaMedica();
                llenar(rs, cita);
                return cita;
            }
        }
    }

}
