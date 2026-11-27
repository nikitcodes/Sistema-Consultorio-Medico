package pe.edu.pucp.vizvall.dao.impl.persona;

import pe.edu.pucp.vizvall.dao.persona.MedicoEspecialistaDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.EspecialidadMedica;
import pe.edu.pucp.vizvall.model.enums.TipoPersona;
import pe.edu.pucp.vizvall.model.persona.MedicoEspecialista;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicoEspecialistaDAOImpl implements MedicoEspecialistaDAO {

    private MedicoDAOImpl medicoDAO = new MedicoDAOImpl();


    @Override
    public List<MedicoEspecialista> listar(boolean esValido) throws SQLException {
        String sql = "{call sp_medico_especialista_listar()}";
        Connection con = TransactionContext.getConnection();
        List<MedicoEspecialista> medicos = new ArrayList<>();

        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                MedicoEspecialista medico = new MedicoEspecialista();
                medico.setId(rs.getInt("id"));
                medico.setEsFreelance(rs.getBoolean("es_freelance"));
                medico.setPorcentajeHonorario(rs.getDouble("porcentaje_honorario"));
                medico.setHonorariosAcumuladosMes(rs.getDouble("honorarios_acumulados_mes"));
                medicos.add(medico);
            }
        }

        if(!medicos.isEmpty()){
            medicoDAO.listarTodos(medicos, esValido);
        }

        return medicos;
    }

    @Override
    public MedicoEspecialista encontrarPorID(Integer id,boolean esValido) throws SQLException {
        String sql = "{call sp_medico_especialista_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        MedicoEspecialista medico = null;

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    medico = new MedicoEspecialista();
                    medico.setId(rs.getInt("id"));
                    medico.setEsFreelance(rs.getBoolean("es_freelance"));
                    medico.setPorcentajeHonorario(rs.getDouble("porcentaje_honorario"));
                    medico.setHonorariosAcumuladosMes(rs.getDouble("honorarios_acumulados_mes"));
                }
            }
        }

        if (medico != null) {
            medicoDAO.listarUno(medico,esValido);
        }
        return medico;
    }

    @Override
    public void insertar(MedicoEspecialista modelo) throws SQLException {
        modelo.setTipoPersona(TipoPersona.MEDICO_ESPECIALISTA);

        medicoDAO.insertar(modelo);

        String sql = "{call sp_medico_especialista_insertar(?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getId());
            cs.setBoolean(2, modelo.getEsFreelance());
            cs.setDouble(3, modelo.getPorcentajeHonorario());
            cs.setDouble(4, modelo.getHonorariosAcumuladosMes());
            cs.execute();
        }
    }

    @Override
    public void actualizar(MedicoEspecialista modelo) throws SQLException {
        modelo.setTipoPersona(TipoPersona.MEDICO_ESPECIALISTA);

        medicoDAO.actualizar(modelo);

        String sql = "{call sp_medico_especialista_modificar(?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getId());
            cs.setBoolean(2, modelo.getEsFreelance());
            cs.setDouble(3, modelo.getPorcentajeHonorario());
            cs.setDouble(4, modelo.getHonorariosAcumuladosMes());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_medico_especialista_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }

        medicoDAO.eliminar(id);
    }

    @Override
    public List<MedicoEspecialista> listarPorEspecialidad(EspecialidadMedica especialidad, boolean esValido) throws SQLException {

        String sql =
                "{call sp_medico_especialista_listar_por_especialidad(?)}";

        Connection con = TransactionContext.getConnection();
        List<MedicoEspecialista> medicos = new ArrayList<>();

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, especialidad.name());

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    MedicoEspecialista medico =
                            new MedicoEspecialista();

                    medico.setId(rs.getInt("id"));
                    medico.setEsFreelance(
                            rs.getBoolean("es_freelance"));
                    medico.setPorcentajeHonorario(
                            rs.getDouble("porcentaje_honorario"));
                    medico.setHonorariosAcumuladosMes(
                            rs.getDouble("honorarios_acumulados_mes"));

                    medicos.add(medico);
                }
            }
        }

        if (!medicos.isEmpty()) {
            medicoDAO.listarTodos(medicos, esValido);
        }

        return medicos;
    }


}