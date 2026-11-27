package pe.edu.pucp.vizvall.dao.impl.persona;

import pe.edu.pucp.vizvall.dao.persona.PersonaDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.TipoPersona;
import pe.edu.pucp.vizvall.model.persona.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class PersonaDAOImpl implements PersonaDAO {


    @Override
    public void cargar(int id, Persona destino) throws SQLException {
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall("{call sp_persona_obtener_por_id(?)}")) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    llenar(rs, destino);
                }

            }
        }
    }

    public boolean existePorDni(String dni, int excluirId)
            throws SQLException {

        String sql = "{call sp_persona_existe_por_dni(?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, dni);
            cs.setInt(2, excluirId);
            try (ResultSet rs = cs.executeQuery()) {
                return rs.next() && rs.getBoolean("existe");
            }
        }
    }

    @Override
    public void llenarPersona(Collection<? extends Persona> destinos) throws SQLException {
        Map<Integer, Persona> porID = new HashMap<>();
        for (Persona p : destinos) porID.put(p.getId(), p);
        String sql = "{call sp_persona_listar()}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                Persona persona = porID.get(rs.getInt("id"));
                if (persona != null) {
                    llenar(rs, persona);
                }
            }
        }
    }

    private void llenar(ResultSet rs, Persona persona) throws SQLException {
        persona.setId(rs.getInt("id"));
        persona.setDni(rs.getString("dni"));
        persona.setNombres(rs.getString("nombres"));
        persona.setApellidos(rs.getString("apellidos"));
        persona.setTelefono(rs.getString("telefono"));
        persona.setCorreo(rs.getString("correo"));
        persona.setFechaNacimiento(rs.getObject("fecha_nacimiento", LocalDate.class));
    }



    @Override
    public void insertar(Persona modelo) throws SQLException {
        String sql = "{call sp_persona_insertar(?,?,?,?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, modelo.getTipoPersona().name());
            cs.setString(2, modelo.getDni());
            cs.setString(3, modelo.getNombres());
            cs.setString(4, modelo.getApellidos());
            cs.setString(5, modelo.getTelefono());
            cs.setString(6, modelo.getCorreo());
            cs.setObject(7, modelo.getFechaNacimiento());
            cs.registerOutParameter(8, Types.INTEGER);
            cs.execute();
            modelo.setId(cs.getInt(8));
        }
    }

    @Override
    public void actualizar(Persona modelo) throws SQLException {
        String sql = "{call sp_persona_modificar(?,?,?,?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getId());
            cs.setString(2, modelo.getTipoPersona().name());
            cs.setString(3, modelo.getDni());
            cs.setString(4, modelo.getNombres());
            cs.setString(5, modelo.getApellidos());
            cs.setString(6, modelo.getTelefono());
            cs.setString(7, modelo.getCorreo());
            cs.setObject(8, modelo.getFechaNacimiento());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_persona_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
    }
}
