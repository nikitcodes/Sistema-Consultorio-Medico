package pe.edu.pucp.vizvall.model.auth;

import pe.edu.pucp.vizvall.model.enums.TipoPersona;


public class SesionUsuario {
    private int personaId;
    private TipoPersona tipoPersona;
    private String rol;
    private String dni;
    private String nombres;
    private String apellidos;
    private String correo;

    private boolean contrasenaEsDni;

    public SesionUsuario() {
    }

    public static SesionUsuario desde(CredencialUsuario c) {
        SesionUsuario s = new SesionUsuario();
        s.setPersonaId(c.getPersonaId());
        s.setTipoPersona(c.getTipoPersona());
        s.setRol(rolDe(c.getTipoPersona()));
        s.setDni(c.getDni());
        s.setNombres(c.getNombres());
        s.setApellidos(c.getApellidos());
        s.setCorreo(c.getCorreo() != null ? c.getCorreo() : "");
        return s;
    }

    private static String rolDe(TipoPersona tipo) {
        return switch (tipo) {
            case PACIENTE -> "PACIENTE";
            case MEDICO_GENERAL, MEDICO_ESPECIALISTA -> "MEDICO";
            case PERSONAL_ENFERMERIA -> "ENFERMERA";
            case PERSONAL_ADMINISTRATIVO -> "ADMINISTRADOR";
        };
    }

    public int getPersonaId() { return personaId; }
    public void setPersonaId(int personaId) { this.personaId = personaId; }

    public TipoPersona getTipoPersona() { return tipoPersona; }
    public void setTipoPersona(TipoPersona tipoPersona) { this.tipoPersona = tipoPersona; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public boolean isContrasenaEsDni() { return contrasenaEsDni; }
    public void setContrasenaEsDni(boolean contrasenaEsDni) { this.contrasenaEsDni = contrasenaEsDni; }
}
