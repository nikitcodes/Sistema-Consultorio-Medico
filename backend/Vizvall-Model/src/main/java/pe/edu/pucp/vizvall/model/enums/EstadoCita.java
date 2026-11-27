package pe.edu.pucp.vizvall.model.enums;


public enum EstadoCita {
    PENDIENTE("Pendiente de confirmación"),//pago
    CONFIRMADA("Confirmada con adelanto"),
    TRIAJE_REALIZADO("Triaje realizado"),
    ATENDIDA("Atendida por médico"),
    CANCELADA("Cancelada"),
    REPROGRAMADA("Reprogramada");

    private final String descripcion;

    EstadoCita(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
