package pe.edu.pucp.vizvall.model.enums;


public enum TipoServicio {
    CONSULTA_MEDICA("Consulta Médica General o Especializada"),
    PROCEDIMIENTO_CARDIOVASCULAR("Curaciones complejas / Pie Diabético"),
    EXAMEN_LABORATORIO("Examen de Laboratorio Clínico Tercerizado"),
    ECOGRAFIA("Estudio de Ecografía");

    private final String descripcion;

    TipoServicio(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
