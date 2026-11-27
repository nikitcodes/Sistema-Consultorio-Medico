package pe.edu.pucp.vizvall.dao.impl.laboratorio;


import pe.edu.pucp.vizvall.dao.impl.persona.MedicoEspecialistaDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.MedicoGeneralDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.servicio.ExamenLaboratorioDAOImpl;
import pe.edu.pucp.vizvall.dao.laboratorio.OrdenLaboratorioDAO;

import pe.edu.pucp.vizvall.dao.atencion.AtencionMedicaDAO;
import pe.edu.pucp.vizvall.dao.impl.atencion.AtencionMedicaDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.MedicoDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.PacienteDAOImpl;
import pe.edu.pucp.vizvall.dao.persona.MedicoDAO;
import pe.edu.pucp.vizvall.dao.persona.MedicoEspecialistaDAO;
import pe.edu.pucp.vizvall.dao.persona.MedicoGeneralDAO;
import pe.edu.pucp.vizvall.dao.persona.PacienteDAO;
import pe.edu.pucp.vizvall.dao.servicio.ExamenLaboratorioDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.EstadoMuestra;
import pe.edu.pucp.vizvall.model.laboratorio.OrdenLaboratorio;
import pe.edu.pucp.vizvall.model.persona.MedicoEspecialista;
import pe.edu.pucp.vizvall.model.persona.MedicoGeneral;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrdenLaboratorioDAOImpl implements OrdenLaboratorioDAO {

    private PacienteDAO pacienteDAO = new PacienteDAOImpl();
    private MedicoDAO medicoDAO = new MedicoDAOImpl();
    private ExamenLaboratorioDAO examenDAO = new ExamenLaboratorioDAOImpl();
    private MedicoEspecialistaDAO medicoEspecialistaDAO=new MedicoEspecialistaDAOImpl();
    private MedicoGeneralDAO medicoGeneralDAO=new MedicoGeneralDAOImpl();

    public void llenar(ResultSet rs, OrdenLaboratorio orden) throws SQLException {
        orden.setIdOrden(rs.getInt("id"));
        orden.setCodigoOrden(rs.getString("codigo_orden"));

        int pacienteId = rs.getInt("paciente_id");
        if (!rs.wasNull()) {
            orden.setPaciente(pacienteDAO.encontrarPorID(pacienteId));
        }
        int medicoId = rs.getInt("medico_solicitante_id");
        if (!rs.wasNull()) {
            MedicoEspecialista mde=medicoEspecialistaDAO.encontrarPorID(medicoId,true);
            if(mde==null){
                MedicoGeneral mdg=medicoGeneralDAO.encontrarPorID(medicoId,true);
                orden.setMedicoSolicitante(mdg);
            }   else{
                orden.setMedicoSolicitante(mde);
            }

        }
        int examenId = rs.getInt("examen_id");
        if (!rs.wasNull()) {
            orden.setExamen(examenDAO.encontrarPorID(examenId));
        }

        orden.setEstadoMuestra(EstadoMuestra.valueOf(rs.getString("estado_muestra")));
        orden.setRutaPdfResultado(rs.getString("ruta_pdf_resultado"));
        orden.setFechaTomaMuestra(rs.getObject("fecha_toma_muestra", LocalDateTime.class));
        orden.setFechaResultado(rs.getObject("fecha_resultado", LocalDateTime.class));
        orden.setEntregadoImpreso(rs.getBoolean("entregado_impreso"));
        AtencionMedicaDAO atencionDAO = new AtencionMedicaDAOImpl();

        int atencionId = rs.getInt("atencion_medica_id");
        if (!rs.wasNull()) {
            orden.setAtencionMedica(atencionDAO.encontrarPorID(atencionId,true));

        }
    }

    @Override
    public List<OrdenLaboratorio> listar() throws SQLException {
        String sql = "{call sp_orden_laboratorio_listar()}";
        Connection con = TransactionContext.getConnection();
        List<OrdenLaboratorio> ordenes = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                OrdenLaboratorio orden = new OrdenLaboratorio();
                llenar(rs, orden);
                ordenes.add(orden);
            }
        }
        return ordenes;
    }

    @Override
    public OrdenLaboratorio encontrarPorID(Integer id) throws SQLException {
        String sql = "{call sp_orden_laboratorio_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        OrdenLaboratorio orden = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    orden = new OrdenLaboratorio();
                    llenar(rs, orden);
                }
            }
        }
        return orden;
    }

    @Override
    public void insertar(OrdenLaboratorio ordenLaboratorio) throws SQLException {
        String sql = "{call sp_orden_laboratorio_insertar(?,?,?,?,?,?,?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, ordenLaboratorio.getCodigoOrden());
            cs.setInt(2, ordenLaboratorio.getPaciente().getId());
            cs.setInt(3, ordenLaboratorio.getMedicoSolicitante().getId());
            cs.setInt(4, ordenLaboratorio.getExamen().getIdServicio());
            cs.setString(5, ordenLaboratorio.getEstadoMuestra().name());
            cs.setString(6, ordenLaboratorio.getRutaPdfResultado());
            cs.setObject(7, ordenLaboratorio.getFechaTomaMuestra() != null ? ordenLaboratorio.getFechaTomaMuestra() : LocalDateTime.now());
            if (ordenLaboratorio.getFechaResultado() != null) {
                cs.setObject(8, ordenLaboratorio.getFechaResultado());
            } else {
                cs.setNull(8, Types.TIMESTAMP);
            }
            cs.setBoolean(9, ordenLaboratorio.isEntregadoImpreso());

            if (ordenLaboratorio.getAtencionMedica() != null) {
                cs.setInt(10, ordenLaboratorio.getAtencionMedica().getIdAtencion());
            } else {
                cs.setNull(10, Types.INTEGER);
            }

            cs.registerOutParameter(11, Types.INTEGER);
            cs.execute();
            ordenLaboratorio.setIdOrden(cs.getInt(11));
        }
    }

    @Override
    public void actualizar(OrdenLaboratorio ordenLaboratorio) throws SQLException {
        String sql = "{call sp_orden_laboratorio_modificar(?,?,?,?,?,?,?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, ordenLaboratorio.getIdOrden());
            cs.setString(2, ordenLaboratorio.getCodigoOrden());
            cs.setInt(3, ordenLaboratorio.getPaciente().getId());
            cs.setInt(4, ordenLaboratorio.getMedicoSolicitante().getId());
            cs.setInt(5, ordenLaboratorio.getExamen().getIdServicio());
            cs.setString(6, ordenLaboratorio.getEstadoMuestra().name());
            cs.setString(7, ordenLaboratorio.getRutaPdfResultado());
            cs.setObject(8, ordenLaboratorio.getFechaTomaMuestra() != null ? ordenLaboratorio.getFechaTomaMuestra() : LocalDateTime.now());
            if (ordenLaboratorio.getFechaResultado() != null) {
                cs.setObject(9, ordenLaboratorio.getFechaResultado());
            } else {
                cs.setNull(9, Types.TIMESTAMP);
            }
            cs.setBoolean(10, ordenLaboratorio.isEntregadoImpreso());
            if (ordenLaboratorio.getAtencionMedica() != null) {
                cs.setInt(11, ordenLaboratorio.getAtencionMedica().getIdAtencion());
            } else {
                cs.setNull(11, Types.INTEGER);
            }
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_orden_laboratorio_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
    }

    @Override
    public List<OrdenLaboratorio> listarPorPaciente(int idPaciente) throws SQLException {
        String sql = "{call sp_orden_laboratorio_listar_por_paciente(?)}";
        Connection con = TransactionContext.getConnection();
        List<OrdenLaboratorio> ordenes = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idPaciente);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    OrdenLaboratorio orden = new OrdenLaboratorio();
                    llenar(rs, orden);
                    ordenes.add(orden);
                }
            }
        }
        return ordenes;
    }

    @Override
    public OrdenLaboratorio encontrarPorCodigoYPaciente(String codigoOrden, int idPaciente) throws SQLException {
        String sql = "{call sp_orden_laboratorio_obtener_por_codigo_y_paciente(?,?)}";
        Connection con = TransactionContext.getConnection();
        OrdenLaboratorio orden = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, codigoOrden);
            cs.setInt(2, idPaciente);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    orden = new OrdenLaboratorio();
                    llenar(rs, orden);
                }
            }
        }
        return orden;
    }
}