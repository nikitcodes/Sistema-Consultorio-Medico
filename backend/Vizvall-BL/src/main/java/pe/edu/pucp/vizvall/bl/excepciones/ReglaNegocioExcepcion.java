package pe.edu.pucp.vizvall.bl.excepciones;

public class ReglaNegocioExcepcion extends BLExcepcion{
    public ReglaNegocioExcepcion(String mensaje) {
        super(mensaje);
    }

    public ReglaNegocioExcepcion(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

}
