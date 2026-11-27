package pe.edu.pucp.vizvall.dao.impl.persona;

import pe.edu.pucp.vizvall.dao.persona.MedicoGeneralDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.EspecialidadMedica;
import pe.edu.pucp.vizvall.model.enums.TipoPersona;
import pe.edu.pucp.vizvall.model.persona.MedicoEspecialista;
import pe.edu.pucp.vizvall.model.persona.MedicoGeneral;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MedicoGeneralDAOImpl implements MedicoGeneralDAO {



    @Override
    public List<MedicoGeneral> listar(boolean esValido) throws SQLException {
        String sql = "{call sp_medico_general_listar()}";
        Connection con = TransactionContext.getConnection();
        List<MedicoGeneral> medicos = new ArrayList<>();

        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                MedicoGeneral medico = new MedicoGeneral();
                medico.setId(rs.getInt("id"));
                medico.setBonoPorEcografia(rs.getDouble("bono_por_ecografia"));
                medico.setCantidadEcografiasMes(rs.getInt("cantidad_ecografias_mes"));
                medicos.add(medico);
            }
        }

        if (!medicos.isEmpty()) {
            MedicoDAOImpl medicoDAO = new MedicoDAOImpl();
            medicoDAO.listarTodos(medicos,esValido);
        }

        return medicos;
    }

    @Override
    public MedicoGeneral encontrarPorID(Integer id,boolean esValido) throws SQLException {
        String sql = "{call sp_medico_general_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        MedicoGeneral medico = null;

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    medico = new MedicoGeneral();
                    medico.setId(rs.getInt("id"));
                    medico.setBonoPorEcografia(rs.getDouble("bono_por_ecografia"));
                    medico.setCantidadEcografiasMes(rs.getInt("cantidad_ecografias_mes"));
                }
            }
        }

        if (medico != null) {
            MedicoDAOImpl medicoDAO = new MedicoDAOImpl();
            medicoDAO.listarUno(medico,esValido);
        }
        return medico;
    }

    @Override
    public void insertar(MedicoGeneral modelo) throws SQLException {
        modelo.setTipoPersona(TipoPersona.MEDICO_GENERAL);

        MedicoDAOImpl medicoDAO = new MedicoDAOImpl();
        medicoDAO.insertar(modelo);

        String sql = "{call sp_medico_general_insertar(?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getId());
            cs.setDouble(2, modelo.getBonoPorEcografia());
            cs.setInt(3, modelo.getCantidadEcografiasMes());
            cs.execute();
        }
    }

    @Override
    public void actualizar(MedicoGeneral modelo) throws SQLException {
        modelo.setTipoPersona(TipoPersona.MEDICO_GENERAL);

        MedicoDAOImpl medicoDAO = new MedicoDAOImpl();
        medicoDAO.actualizar(modelo);

        String sql = "{call sp_medico_general_modificar(?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getId());
            cs.setDouble(2, modelo.getBonoPorEcografia());
            cs.setInt(3, modelo.getCantidadEcografiasMes());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_medico_general_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }

        MedicoDAOImpl medicoDAO = new MedicoDAOImpl();
        medicoDAO.eliminar(id);
    }

    @Override
    public List<MedicoGeneral> listarPorEspecialidad(
            EspecialidadMedica especialidad,
            boolean esValido
    ) throws SQLException {

        String sql =
                "{call sp_medico_general_listar_por_especialidad(?)}";

        Connection con = TransactionContext.getConnection();
        List<MedicoGeneral> medicos = new ArrayList<>();

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, especialidad.name());

            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    MedicoGeneral medico = new MedicoGeneral();

                    medico.setId(rs.getInt("id"));
                    medico.setBonoPorEcografia(
                            rs.getDouble("bono_por_ecografia"));
                    medico.setCantidadEcografiasMes(
                            rs.getInt("cantidad_ecografias_mes"));

                    medicos.add(medico);
                }
            }
        }


        if (!medicos.isEmpty()) {
            MedicoDAOImpl medicoDAO = new MedicoDAOImpl();
            medicoDAO.listarTodos(medicos, esValido);
        }

        return medicos;
    }
}