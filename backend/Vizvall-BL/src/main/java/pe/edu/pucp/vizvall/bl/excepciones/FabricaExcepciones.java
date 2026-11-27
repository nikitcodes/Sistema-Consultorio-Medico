package pe.edu.pucp.vizvall.bl.excepciones;

import java.sql.SQLException;

public class FabricaExcepciones {




    private FabricaExcepciones() {
    }

    public static RecursoNoEncontradoExcepcion noEncontrado(String recurso, int id) {
        return new RecursoNoEncontradoExcepcion(
                "No se encontró " + recurso + " con ID " + id + ".");
    }

    public static ReglaNegocioExcepcion reglaNegocio(String mensaje) {
        return new ReglaNegocioExcepcion(mensaje);
    }

    public static RecursoDuplicadoExcepcion duplicado(String recurso) {
        return new RecursoDuplicadoExcepcion(
                "Ya existe " + recurso + " con esos datos.");
    }

    public static ValidacionExcepcion validacion(String campo, String requisito) {
        return new ValidacionExcepcion("El campo " + campo + " " + requisito + ".");
    }



    public static CredencialesInvalidasExcepcion credencialesInvalidas() {
        return new CredencialesInvalidasExcepcion("Usuario o contraseña incorrectos.");
    }


    public static BLExcepcion traducir(
            SQLException causa,
            String operacion,
            String recurso) {
        String mensaje = "No se pudo " + operacion + " " + recurso;

        switch (causa.getErrorCode()) {
            case 1062: return new RecursoDuplicadoExcepcion(mensaje + ": existen datos únicos duplicados.", causa);
            case 1451: return new ReglaNegocioExcepcion(mensaje + ": el registro tiene datos asociados.", causa);
            case 1452: return new ReglaNegocioExcepcion(mensaje + ": un registro relacionado no existe.",
                    causa);
            case 1406: return new ValidacionExcepcion(mensaje + ": un dato excede la longitud permitida.", causa);
            case 1048: return new ValidacionExcepcion(mensaje + ": falta un dato obligatorio.", causa);
            default:   return new AccesoDatosExcepcion(mensaje + ".", causa);
        }

    }
}
