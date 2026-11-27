package pe.edu.pucp.vizvall.model.enums;


public enum CargoAdministrativo {
    GERENTE_GENERAL("Gerente General (Ing. de Sistemas / Dueño)"),
    DIRECTOR_MEDICO("Director Médico"),
    ADMINISTRADOR("Administrador(a) / Marketing"),
    SECRETARIA("Secretaria / Recepción"),
    ENFERMERA_JEFE("Enfermera Responsable");

    private final String descripcion;

    CargoAdministrativo(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
