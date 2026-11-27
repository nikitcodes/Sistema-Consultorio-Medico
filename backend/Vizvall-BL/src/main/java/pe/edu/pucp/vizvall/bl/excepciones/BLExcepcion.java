package pe.edu.pucp.vizvall.bl.excepciones;

public abstract class BLExcepcion extends RuntimeException {

    protected BLExcepcion(String mensaje) {
        super(mensaje);
    }

    protected BLExcepcion(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }


}
