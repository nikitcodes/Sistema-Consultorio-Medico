package pe.edu.pucp.vizvall.dao.auth;

import pe.edu.pucp.vizvall.model.auth.CredencialUsuario;

import java.sql.SQLException;

public interface AutenticacionDAO {
    CredencialUsuario obtenerCredencial(String usuario) throws SQLException;
    CredencialUsuario obtenerCredencialPorId(int personaId) throws SQLException;
    void actualizarContrasena(int personaId, String contrasena) throws SQLException;
}
