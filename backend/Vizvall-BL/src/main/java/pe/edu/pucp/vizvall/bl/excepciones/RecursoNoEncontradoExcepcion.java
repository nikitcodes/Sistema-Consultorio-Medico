package pe.edu.pucp.vizvall.bl.excepciones;

public class RecursoNoEncontradoExcepcion extends BLExcepcion{

    public RecursoNoEncontradoExcepcion(String mensaje) {
        super(mensaje);
    }

    public RecursoNoEncontradoExcepcion(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
