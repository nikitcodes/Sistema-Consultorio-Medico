package pe.edu.pucp.vizvall.bl.excepciones;

public class RecursoDuplicadoExcepcion extends BLExcepcion{
    public RecursoDuplicadoExcepcion(String mensaje) {
        super(mensaje);
    }

    public RecursoDuplicadoExcepcion(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

}
