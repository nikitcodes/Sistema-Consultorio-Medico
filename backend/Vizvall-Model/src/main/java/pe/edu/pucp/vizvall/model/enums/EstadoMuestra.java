package pe.edu.pucp.vizvall.model.enums;


public enum EstadoMuestra {
    MUESTRA_TOMADA("Muestra tomada en triaje"),
    ENVIADA_A_LABORATORIO("Enviada a laboratorio externo"),
    RESULTADO_RECIBIDO("Resultado recibido en PDF"),
    ENTREGADA_AL_PACIENTE("Resultado enviado / impreso"),
    PENDIENTE_TOMA("Emitido,pero aun no hecho");

    private final String detalle;

    EstadoMuestra(String detalle) {
        this.detalle = detalle;
    }

    public String getDetalle() {
        return detalle;
    }
}
