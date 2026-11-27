package pe.edu.pucp.vizvall.bl.impl.auth;

import pe.edu.pucp.vizvall.bl.auth.AutenticacionBL;
import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.impl.persona.PacienteBLImpl;
import pe.edu.pucp.vizvall.bl.persona.PacienteBL;
import pe.edu.pucp.vizvall.bl.seguridad.CuentaInicial;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.auth.AutenticacionDAO;
import pe.edu.pucp.vizvall.dao.impl.auth.AutenticacionDAOImpl;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.auth.CredencialUsuario;
import pe.edu.pucp.vizvall.model.auth.SesionUsuario;
import pe.edu.pucp.vizvall.model.persona.Paciente;

import java.sql.SQLException;

public class AutenticacionBLImpl implements AutenticacionBL {

    private static final String RECURSO = "la cuenta de usuario";

    private final AutenticacionDAO autenticacionDAO = new AutenticacionDAOImpl();
    private final PacienteBL pacienteBL = new PacienteBLImpl();

    @Override
    public SesionUsuario iniciarSesion(String usuario, String contrasena) {
        if (usuario == null || usuario.isBlank() || contrasena == null || contrasena.isEmpty()) {
            throw FabricaExcepciones.validacion("usuario y contraseña", "son obligatorios");
        }
        try {
            CredencialUsuario c = autenticacionDAO.obtenerCredencial(usuario.trim());

            if (c == null || c.getContrasena() == null || !contrasena.equals(c.getContrasena())) {
                throw FabricaExcepciones.credencialesInvalidas();
            }
            SesionUsuario sesion = SesionUsuario.desde(c);
            sesion.setContrasenaEsDni(contrasena.equals(c.getDni()));
            return sesion;

        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public SesionUsuario registrarPaciente(Paciente paciente) {
        pacienteBL.insertar(paciente);
        try {
            CredencialUsuario c = autenticacionDAO.obtenerCredencialPorId(paciente.getId());
            SesionUsuario sesion = SesionUsuario.desde(c);
            sesion.setContrasenaEsDni(true);
            return sesion;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void cambiarContrasena(int personaId, String contrasenaActual, String contrasenaNueva) {
        Validacion.id(personaId, "La persona");
        Validacion.textoObligatorio(contrasenaActual, "La contraseña actual");
        Validacion.contrasena(contrasenaNueva);
        if (contrasenaNueva.equals(contrasenaActual)) {
            throw FabricaExcepciones.reglaNegocio("La nueva contraseña debe ser distinta a la actual.");
        }
        try {
            TransactionContext.begin();
            CredencialUsuario c = autenticacionDAO.obtenerCredencialPorId(personaId);
            if (c == null) {
                throw FabricaExcepciones.noEncontrado("la persona", personaId);
            }
            if (c.getContrasena() == null || !contrasenaActual.equals(c.getContrasena())) {
                throw FabricaExcepciones.credencialesInvalidas();
            }
            autenticacionDAO.actualizarContrasena(personaId, contrasenaNueva);
            TransactionContext.commit();

        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "actualizar la contraseña de", RECURSO);
        } catch (RuntimeException e) {
            TransactionContext.rollback();
            throw e;
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void restablecerContrasena(int personaId) {
        Validacion.id(personaId, "La persona");
        try {
            TransactionContext.begin();
            CredencialUsuario c = autenticacionDAO.obtenerCredencialPorId(personaId);
            if (c == null) {
                throw FabricaExcepciones.noEncontrado("la persona", personaId);
            }
            CuentaInicial.asignar(personaId, c.getDni());
            TransactionContext.commit();

        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "restablecer la contraseña de", RECURSO);
        } catch (RuntimeException e) {
            TransactionContext.rollback();
            throw e;
        } finally {
            TransactionContext.close();
        }
    }
}
