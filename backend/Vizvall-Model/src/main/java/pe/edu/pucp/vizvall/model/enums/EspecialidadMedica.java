package pe.edu.pucp.vizvall.model.enums;


public enum EspecialidadMedica {
    MEDICINA_GENERAL("Medicina General", false, false),
    CIRUGIA_CARDIOVASCULAR("Cirugía Cardiovascular", true, true),
    GINECOLOGIA("Ginecología", true, false),
    TRAUMATOLOGIA("Traumatología", true, false),
    OFTALMOLOGIA("Oftalmología", true, false),
    NUTRICION("Nutrición", true, false),
    UROLOGIA("Urología", true, false),
    MEDICINA_INTERNA("Medicina Interna", true, false);

    private final String nombreVisible;
    private final boolean esEspecialidadPura;
    private final boolean esEspecialidadCoreRentable;

    EspecialidadMedica(String nombreVisible, boolean esEspecialidadPura, boolean esEspecialidadCoreRentable) {
        this.nombreVisible = nombreVisible;
        this.esEspecialidadPura = esEspecialidadPura;
        this.esEspecialidadCoreRentable = esEspecialidadCoreRentable;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    public boolean isEsEspecialidadPura() {
        return esEspecialidadPura;
    }

    public boolean isEsEspecialidadCoreRentable() {
        return esEspecialidadCoreRentable;
    }
}
