package pe.edu.pucp.vizvall.dao.impl.servicio;

import pe.edu.pucp.vizvall.dao.impl.persona.MedicoEspecialistaDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.MedicoGeneralDAOImpl;
import pe.edu.pucp.vizvall.dao.persona.MedicoEspecialistaDAO;
import pe.edu.pucp.vizvall.dao.persona.MedicoGeneralDAO;
import pe.edu.pucp.vizvall.dao.servicio.ConsultaMedicaDAO;
import pe.edu.pucp.vizvall.dao.servicio.ServicioMedicoDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.EspecialidadMedica;
import pe.edu.pucp.vizvall.model.enums.TipoServicio;
import pe.edu.pucp.vizvall.model.persona.Medico;
import pe.edu.pucp.vizvall.model.persona.MedicoEspecialista;
import pe.edu.pucp.vizvall.model.persona.MedicoGeneral;
import pe.edu.pucp.vizvall.model.servicio.ConsultaMedica;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConsultaMedicaDAOImpl implements ConsultaMedicaDAO {

    private final ServicioMedicoDAO servicioMedicoDAO = new ServicioMedicoDAOImpl();
    private final MedicoEspecialistaDAO medicoEspecialistaDAO = new MedicoEspecialistaDAOImpl();
    private final MedicoGeneralDAO medicoGeneralDAO = new MedicoGeneralDAOImpl();

    private int llenar(ResultSet rs, ConsultaMedica consulta) throws SQLException {
        consulta.setIdServicio(rs.getInt("id"));
        consulta.setEspecialidad(EspecialidadMedica.valueOf(rs.getString("especialidad")));
        consulta.setPorcentajeRetencionCentro(rs.getDouble("porcentaje_retencion_centro"));
        return rs.getInt("medico_asignado_id");
    }

    private Medico buscarMedico(int idMedico) throws SQLException {
        MedicoEspecialista mde = medicoEspecialistaDAO.encontrarPorID(idMedico,true);
        if (mde == null) {
            MedicoGeneral mdg = medicoGeneralDAO.encontrarPorID(idMedico,true);
            return mdg;
        }   else{
            return mde;
        }

    }

    @Override
    public List<ConsultaMedica> listar() throws SQLException {
        String sql = "{call sp_consulta_medica_listar()}";
        Connection con = TransactionContext.getConnection();
        List<ConsultaMedica> consultas = new ArrayList<>();
        Map<ConsultaMedica, Integer> idMedicoPorConsulta = new HashMap<>();

        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                ConsultaMedica consulta = new ConsultaMedica();
                idMedicoPorConsulta.put(consulta, llenar(rs, consulta));
                consultas.add(consulta);
            }
        }

        Map<Integer, Medico> cache = new HashMap<>();
        for (ConsultaMedica consulta : consultas) {
            int idMedico = idMedicoPorConsulta.get(consulta);
            if (!cache.containsKey(idMedico)) {
                cache.put(idMedico, buscarMedico(idMedico));
            }
            consulta.setMedicoAsignado(cache.get(idMedico));
        }

        if (!consultas.isEmpty()) {
            servicioMedicoDAO.listarTodos(consultas);
        }
        return consultas;
    }

    @Override
    public ConsultaMedica encontrarPorID(Integer id) throws SQLException {
        String sql = "{call sp_consulta_medica_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        ConsultaMedica consulta = null;
        int idMedico = 0;

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    consulta = new ConsultaMedica();
                    idMedico = llenar(rs, consulta);
                }
            }
        }
        if (consulta != null) {
            consulta.setMedicoAsignado(buscarMedico(idMedico));
            servicioMedicoDAO.listarUno(consulta);
        }
        return consulta;
    }

    @Override
    public void insertar(ConsultaMedica modelo) throws SQLException {
        modelo.setTipoServicio(TipoServicio.CONSULTA_MEDICA);

        servicioMedicoDAO.insertar(modelo);

        String sql = "{call sp_consulta_medica_insertar(?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdServicio());
            cs.setString(2, modelo.getEspecialidad().name());
            cs.setInt(3, modelo.getMedicoAsignado().getId());
            cs.setDouble(4, modelo.getPorcentajeRetencionCentro());
            cs.execute();
        }
    }

    @Override
    public void actualizar(ConsultaMedica modelo) throws SQLException {
        modelo.setTipoServicio(TipoServicio.CONSULTA_MEDICA);
        servicioMedicoDAO.actualizar(modelo);
        String sql = "{call sp_consulta_medica_modificar(?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdServicio());
            cs.setString(2, modelo.getEspecialidad().name());
            cs.setInt(3, modelo.getMedicoAsignado().getId());
            cs.setDouble(4, modelo.getPorcentajeRetencionCentro());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_consulta_medica_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
        servicioMedicoDAO.eliminar(id);
    }

    @Override
    public ConsultaMedica buscarPorMedico(int idMedico)
            throws SQLException {

        String sql = "{call sp_consulta_medica_buscar_por_medico(?)}";

        Connection con = TransactionContext.getConnection();
        ConsultaMedica consulta = null;
        int idMedicoAsignado = 0;

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idMedico);

            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    consulta = new ConsultaMedica();
                    idMedicoAsignado = llenar(rs, consulta);

                    if (rs.next()) {
                        throw new SQLException(
                                "Existe más de una consulta médica "
                                        + "configurada para el médico " + idMedico);
                    }
                }
            }
        }

        if (consulta != null) {
            consulta.setMedicoAsignado(
                    buscarMedico(idMedicoAsignado));


            servicioMedicoDAO.listarUno(consulta);
        }

        return consulta;
    }
}