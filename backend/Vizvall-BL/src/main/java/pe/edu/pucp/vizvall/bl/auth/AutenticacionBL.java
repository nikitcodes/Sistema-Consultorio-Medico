package pe.edu.pucp.vizvall.bl.auth;

import pe.edu.pucp.vizvall.model.auth.SesionUsuario;
import pe.edu.pucp.vizvall.model.persona.Paciente;

public interface AutenticacionBL {
    SesionUsuario iniciarSesion(String usuario, String contrasena);

    SesionUsuario registrarPaciente(Paciente paciente);

    void cambiarContrasena(int personaId, String contrasenaActual, String contrasenaNueva);

    void restablecerContrasena(int personaId);
}
