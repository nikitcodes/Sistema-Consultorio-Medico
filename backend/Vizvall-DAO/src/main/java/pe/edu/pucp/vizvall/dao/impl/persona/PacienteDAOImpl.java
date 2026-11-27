package pe.edu.pucp.vizvall.dao.impl.persona;

import pe.edu.pucp.vizvall.dao.persona.PacienteDAO;
import pe.edu.pucp.vizvall.dao.persona.PersonaDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.TipoPersona;
import pe.edu.pucp.vizvall.model.persona.Paciente;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PacienteDAOImpl implements PacienteDAO {

    private PersonaDAO personadao = new PersonaDAOImpl();


    @Override
    public List<Paciente> listar() throws SQLException {
        String sql = "{call sp_paciente_listar()}";
        Connection con = TransactionContext.getConnection();
        List<Paciente> pacientes = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                Paciente paciente = new Paciente();
                paciente.setId(rs.getInt("id"));
                paciente.setContactoEmergencia(rs.getString("contacto_emergencia"));
                pacientes.add(paciente);
            }

        }
        personadao.llenarPersona(pacientes);

        return pacientes;
    }

    @Override
    public Paciente encontrarPorID(Integer id) throws SQLException {
        String sql = "{call sp_paciente_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        Paciente paciente = null;

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    paciente = new Paciente();
                    paciente.setId(rs.getInt("id"));
                    paciente.setContactoEmergencia(rs.getString("contacto_emergencia"));

                }
            }
        }
        if (paciente != null) {
            personadao.cargar(paciente.getId(), paciente);
        }
        return paciente;
    }


    @Override
    public void insertar(Paciente modelo) throws SQLException {
        modelo.setTipoPersona(TipoPersona.PACIENTE);

        personadao.insertar(modelo);
        String sql = "{call sp_paciente_insertar(?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getId());
            cs.setString(2, modelo.getContactoEmergencia());
            cs.execute();
        }
    }

    @Override
    public void actualizar(Paciente modelo) throws SQLException {
        modelo.setTipoPersona(TipoPersona.PACIENTE);
        personadao.actualizar(modelo);
        String sql = "{call sp_paciente_modificar(?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getId());
            cs.setString(2, modelo.getContactoEmergencia());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_paciente_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
        personadao.eliminar(id);

    }
}
