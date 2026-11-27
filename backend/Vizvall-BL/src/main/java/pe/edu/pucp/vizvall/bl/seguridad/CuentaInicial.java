package pe.edu.pucp.vizvall.bl.seguridad;

import pe.edu.pucp.vizvall.dao.auth.AutenticacionDAO;
import pe.edu.pucp.vizvall.dao.impl.auth.AutenticacionDAOImpl;

import java.sql.SQLException;


public final class CuentaInicial {

    private static final AutenticacionDAO autenticacionDAO = new AutenticacionDAOImpl();

    private CuentaInicial() {
    }

    public static void asignar(int personaId, String dni) throws SQLException {
        autenticacionDAO.actualizarContrasena(personaId, dni);
    }
}
