package pe.edu.pucp.vizvall.bl.validaciones;

import pe.edu.pucp.vizvall.bl.excepciones.ValidacionExcepcion;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

public final class Validacion {

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");
    private Validacion() {
    }


    public static <T> T obligatorio(T valor, String campo) {
        if (valor == null) {
            throw new ValidacionExcepcion(campo + " es obligatorio.");
        }
        return valor;
    }

    public static void id(int valor, String campo) {
        if (valor <= 0) {
            throw new ValidacionExcepcion(
                    campo + " debe tener un ID válido (mayor que cero).");
        }
    }



    public static void textoObligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionExcepcion(campo + " es obligatorio.");
        }
    }

    public static void longitud(String valor, String campo, int minimo, int maximo) {
        if (minimo < 0 || maximo < minimo) {
            throw new IllegalArgumentException(
                    "Los límites de longitud están mal configurados.");
        }
        textoObligatorio(valor, campo);
        int cantidad = valor.codePointCount(0, valor.length());
        if (cantidad < minimo || cantidad > maximo) {
            throw new ValidacionExcepcion(campo + " debe contener entre "
                    + minimo + " y " + maximo + " caracteres.");
        }
    }

    public static void digitosExactos(String valor, String campo, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad de dígitos debe ser positiva.");
        }
        textoObligatorio(valor, campo);
        if (!valor.matches("[0-9]{" + cantidad + "}")) {
            throw new ValidacionExcepcion(campo + " debe contener exactamente "
                    + cantidad + " dígitos, sin espacios ni letras.");
        }
    }


    public static void dni(String valor) {
        digitosExactos(valor, "El DNI", 8);
    }

    public static void ruc(String valor) {
        digitosExactos(valor, "El RUC", 11);
    }


    public static void cmp(String valor) {
        textoObligatorio(valor, "La colegiatura CMP");
    }

    public static void cep(String valor) {
        textoObligatorio(valor, "La colegiatura CEP");
    }


    public static void celularOpcional(String valor) {
        if (valor != null && !valor.isBlank()) {
            digitosExactos(valor, "El teléfono", 9);
        }
    }


    public static void correoOpcional(String valor) {
        if (valor != null && !valor.isBlank()
                && !valor.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidacionExcepcion("El correo no tiene un formato válido.");
        }
    }


    public static void contrasena(String valor) {
        if (valor == null || valor.isEmpty()) {
            throw new ValidacionExcepcion("La contraseña es obligatoria.");
        }
        if (valor.length() < 6 || valor.length() > 64) {
            throw new ValidacionExcepcion(
                    "La contraseña debe tener entre 6 y 64 caracteres.");
        }
        if (!valor.equals(valor.strip())) {
            throw new ValidacionExcepcion(
                    "La contraseña no puede empezar ni terminar con espacios.");
        }
    }


    public static void noNegativo(double valor, String campo) {
        if (!Double.isFinite(valor) || valor < 0) {
            throw new ValidacionExcepcion(
                    campo + " debe ser un número mayor o igual a cero.");
        }
    }

    public static void positivo(double valor, String campo) {
        if (!Double.isFinite(valor) || valor <= 0) {
            throw new ValidacionExcepcion(
                    campo + " debe ser un número mayor que cero.");
        }
    }

    public static void rango(double valor, String campo, double minimo, double maximo) {
        if (!Double.isFinite(minimo) || !Double.isFinite(maximo) || maximo < minimo) {
            throw new IllegalArgumentException(
                    "Los límites del rango están mal configurados.");
        }
        if (!Double.isFinite(valor) || valor < minimo || valor > maximo) {
            throw new ValidacionExcepcion(campo + " debe estar entre "
                    + minimo + " y " + maximo + ".");
        }
    }

    public static void rango(int valor, String campo, int minimo, int maximo) {
        if (maximo < minimo) {
            throw new IllegalArgumentException(
                    "Los límites del rango están mal configurados.");
        }
        if (valor < minimo || valor > maximo) {
            throw new ValidacionExcepcion(campo + " debe estar entre "
                    + minimo + " y " + maximo + ".");
        }
    }

    public static void proporcion(double valor, String campo) {
        rango(valor, campo, 0.0, 1.0);
    }

    // Para Pago: montoReserva no puede superar montoTotal.
    public static void montoNoMayorQue(double monto, double tope,
                                       String campo, String campoTope) {
        if (monto > tope) {
            throw new ValidacionExcepcion(
                    campo + " no puede superar " + campoTope + ".");
        }
    }


    public static void fechaNacimiento(LocalDate fecha) {
        obligatorio(fecha, "La fecha de nacimiento");
        if (fecha.isAfter(LocalDate.now(ZONA_LIMA))) {
            throw new ValidacionExcepcion(
                    "La fecha de nacimiento no puede ser futura.");
        }
    }

    public static void rangoFechas(LocalDate inicio, LocalDate fin) {
        obligatorio(inicio, "La fecha de inicio");
        obligatorio(fin, "La fecha de fin");
        if (fin.isBefore(inicio)) {
            throw new ValidacionExcepcion(
                    "La fecha de fin no puede ser anterior a la de inicio.");
        }
    }

    public static void horario(LocalTime inicio, LocalTime fin) {
        obligatorio(inicio, "La hora de inicio");
        obligatorio(fin, "La hora de fin");
        if (!fin.isAfter(inicio)) {
            throw new ValidacionExcepcion(
                    "La hora de fin debe ser posterior a la de inicio.");
        }
    }


    public static void presionArterialOpcional(String valor) {
        if (valor != null && !valor.isBlank() && !valor.matches("\\d{2,3}/\\d{2,3}")) {
            throw new ValidacionExcepcion(
                    "La presión arterial debe tener el formato 120/80.");
        }
    }

}
