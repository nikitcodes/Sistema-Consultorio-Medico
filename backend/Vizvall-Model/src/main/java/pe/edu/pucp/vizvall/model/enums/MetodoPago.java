package pe.edu.pucp.vizvall.model.enums;


public enum MetodoPago {
    YAPE("Billetera Digital Yape", true),
    PLIN("Billetera Digital Plin", true),
    EFECTIVO("Efectivo en caja", true),
    TARJETA("Tarjeta Débito/Crédito", false),
    TRANSFERENCIA("Transferencia Bancaria", false);

    private final String nombre;
    private final boolean esFrecuente;

    MetodoPago(String nombre, boolean esFrecuente) {
        this.nombre = nombre;
        this.esFrecuente = esFrecuente;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isEsFrecuente() {
        return esFrecuente;
    }
}
