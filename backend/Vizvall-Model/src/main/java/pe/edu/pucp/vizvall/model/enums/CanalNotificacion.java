package pe.edu.pucp.vizvall.model.enums;


public enum CanalNotificacion {

    NOTIFICACION_PUSH("Notificacion Push del navegador");


    private final String canal;

    CanalNotificacion(String canal) {
        this.canal = canal;
    }

    public String getCanal() {
        return canal;
    }
}
