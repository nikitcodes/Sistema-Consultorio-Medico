package pe.edu.pucp.vizvall.model.enums;

public enum AntecedenteMedico {
    PATOLOGICO("Enfermedades diagnosticadas previamente"),
    NO_PATOLOGICO("Tu estilo de vida, hábitos de alimentación"),
    MEDICAMENTOS("Fármacos que tomas de forma habitual, alergias"),
    NINGUNO("Ninguno");

    private final String descripcion;

    AntecedenteMedico(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
