package pe.edu.pucp.vizvall.dao.impl.auth;

import pe.edu.pucp.vizvall.dao.auth.AutenticacionDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.auth.CredencialUsuario;
import pe.edu.pucp.vizvall.model.enums.TipoPersona;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AutenticacionDAOImpl implements AutenticacionDAO {

    @Override
    public CredencialUsuario obtenerCredencial(String usuario) throws SQLException {
        String sql = "{call sp_persona_obtener_credencial(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, usuario);
            try (ResultSet rs = cs.executeQuery()) {
                return rs.next() ? llenar(rs) : null;
            }
        }
    }

    @Override
    public CredencialUsuario obtenerCredencialPorId(int personaId) throws SQLException {
        String sql = "{call sp_persona_obtener_credencial_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, personaId);
            try (ResultSet rs = cs.executeQuery()) {
                return rs.next() ? llenar(rs) : null;
            }
        }
    }

    @Override
    public void actualizarContrasena(int personaId, String contrasena) throws SQLException {
        String sql = "{call sp_persona_actualizar_contrasena(?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, personaId);
            cs.setString(2, contrasena);
            cs.execute();
        }
    }

    private CredencialUsuario llenar(ResultSet rs) throws SQLException {
        CredencialUsuario c = new CredencialUsuario();
        c.setPersonaId(rs.getInt("id"));
        c.setTipoPersona(TipoPersona.valueOf(rs.getString("tipo_persona")));
        c.setDni(rs.getString("dni"));
        c.setNombres(rs.getString("nombres"));
        c.setApellidos(rs.getString("apellidos"));
        c.setCorreo(rs.getString("correo"));
        c.setContrasena(rs.getString("contrasena"));
        return c;
    }
}
