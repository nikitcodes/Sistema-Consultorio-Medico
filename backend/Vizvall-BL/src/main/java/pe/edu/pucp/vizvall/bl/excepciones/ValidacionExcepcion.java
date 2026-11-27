package pe.edu.pucp.vizvall.bl.excepciones;

public class ValidacionExcepcion extends BLExcepcion{

    public ValidacionExcepcion(String mensaje) {
        super(mensaje);
    }

    public ValidacionExcepcion(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
