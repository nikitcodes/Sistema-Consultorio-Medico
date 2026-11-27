package pe.edu.pucp.vizvall.bl.excepciones;

public class AccesoDatosExcepcion extends BLExcepcion{

    public AccesoDatosExcepcion(String mensaje) {
        super(mensaje);
    }

    public AccesoDatosExcepcion(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
