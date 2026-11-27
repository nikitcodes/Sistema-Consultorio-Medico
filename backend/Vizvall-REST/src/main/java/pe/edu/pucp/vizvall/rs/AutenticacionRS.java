package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.vizvall.bl.auth.AutenticacionBL;
import pe.edu.pucp.vizvall.bl.excepciones.CredencialesInvalidasExcepcion;
import pe.edu.pucp.vizvall.bl.excepciones.RecursoDuplicadoExcepcion;
import pe.edu.pucp.vizvall.bl.excepciones.RecursoNoEncontradoExcepcion;
import pe.edu.pucp.vizvall.bl.excepciones.ReglaNegocioExcepcion;
import pe.edu.pucp.vizvall.bl.excepciones.ValidacionExcepcion;
import pe.edu.pucp.vizvall.bl.impl.auth.AutenticacionBLImpl;
import pe.edu.pucp.vizvall.model.auth.SesionUsuario;
import pe.edu.pucp.vizvall.model.persona.Paciente;

import java.time.LocalDate;


@Path("auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AutenticacionRS {

    private final AutenticacionBL bl = new AutenticacionBLImpl();



    public static class LoginDTO {
        private String usuario;
        private String contrasena;

        public String getUsuario() { return usuario; }
        public void setUsuario(String usuario) { this.usuario = usuario; }
        public String getContrasena() { return contrasena; }
        public void setContrasena(String contrasena) { this.contrasena = contrasena; }
    }

    public static class RegistroPacienteDTO {
        private String dni;
        private String nombres;
        private String apellidos;
        private String telefono;
        private String correo;
        private String fechaNacimiento;
        private String contactoEmergencia;

        public Paciente toModel() {
            Paciente p = new Paciente();
            p.setDni(dni);
            p.setNombres(nombres);
            p.setApellidos(apellidos);
            p.setTelefono(telefono != null ? telefono : "");
            p.setCorreo(correo != null ? correo : "");
            p.setFechaNacimiento(fechaNacimiento != null && !fechaNacimiento.isBlank()
                    ? LocalDate.parse(fechaNacimiento.substring(0, 10)) : null);
            p.setContactoEmergencia(contactoEmergencia != null && !contactoEmergencia.isBlank()
                    ? contactoEmergencia : "No registrado");
            return p;
        }

        public String getDni() { return dni; }
        public void setDni(String dni) { this.dni = dni; }
        public String getNombres() { return nombres; }
        public void setNombres(String nombres) { this.nombres = nombres; }
        public String getApellidos() { return apellidos; }
        public void setApellidos(String apellidos) { this.apellidos = apellidos; }
        public String getTelefono() { return telefono; }
        public void setTelefono(String telefono) { this.telefono = telefono; }
        public String getCorreo() { return correo; }
        public void setCorreo(String correo) { this.correo = correo; }
        public String getFechaNacimiento() { return fechaNacimiento; }
        public void setFechaNacimiento(String fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
        public String getContactoEmergencia() { return contactoEmergencia; }
        public void setContactoEmergencia(String contactoEmergencia) { this.contactoEmergencia = contactoEmergencia; }
    }

    public static class CambioContrasenaDTO {
        private String contrasenaActual;
        private String contrasenaNueva;

        public String getContrasenaActual() { return contrasenaActual; }
        public void setContrasenaActual(String contrasenaActual) { this.contrasenaActual = contrasenaActual; }
        public String getContrasenaNueva() { return contrasenaNueva; }
        public void setContrasenaNueva(String contrasenaNueva) { this.contrasenaNueva = contrasenaNueva; }
    }



    // POST /auth/login
    @POST
    @Path("login")
    public Response login(LoginDTO dto) {
        if (dto == null) return error(Response.Status.BAD_REQUEST, "Faltan las credenciales.");
        try {
            SesionUsuario sesion = bl.iniciarSesion(dto.getUsuario(), dto.getContrasena());
            return Response.ok(sesion).build();
        } catch (RuntimeException e) {
            return mapear(e);
        }
    }

    // POST /auth/registro
    @POST
    @Path("registro")
    public Response registrar(RegistroPacienteDTO dto) {
        if (dto == null) return error(Response.Status.BAD_REQUEST, "Faltan los datos del paciente.");
        try {
            SesionUsuario sesion = bl.registrarPaciente(dto.toModel());
            return Response.status(Response.Status.CREATED).entity(sesion).build();
        } catch (java.time.format.DateTimeParseException e) {
            return error(Response.Status.BAD_REQUEST, "La fecha de nacimiento debe tener el formato yyyy-MM-dd.");
        } catch (RuntimeException e) {
            return mapear(e);
        }
    }

    // PUT /auth/contrasena/{id}
    @PUT
    @Path("contrasena/{id}")
    public Response cambiarContrasena(@PathParam("id") int id, CambioContrasenaDTO dto) {
        if (dto == null) return error(Response.Status.BAD_REQUEST, "Faltan las contraseñas.");
        try {
            bl.cambiarContrasena(id, dto.getContrasenaActual(), dto.getContrasenaNueva());
            return Response.noContent().build();
        } catch (CredencialesInvalidasExcepcion e) {
            return error(Response.Status.UNAUTHORIZED, "La contraseña actual es incorrecta.");
        } catch (RuntimeException e) {
            return mapear(e);
        }
    }

    // PUT /auth/restablecer/{id}
    @PUT
    @Path("restablecer/{id}")
    public Response restablecerContrasena(@PathParam("id") int id) {
        try {
            bl.restablecerContrasena(id);
            return Response.noContent().build();
        } catch (RuntimeException e) {
            return mapear(e);
        }
    }


    private Response mapear(RuntimeException e) {
        if (e instanceof CredencialesInvalidasExcepcion) return error(Response.Status.UNAUTHORIZED, e.getMessage());
        if (e instanceof ValidacionExcepcion)            return error(Response.Status.BAD_REQUEST, e.getMessage());
        if (e instanceof RecursoNoEncontradoExcepcion)   return error(Response.Status.NOT_FOUND, e.getMessage());
        if (e instanceof RecursoDuplicadoExcepcion)      return error(Response.Status.CONFLICT, e.getMessage());
        if (e instanceof ReglaNegocioExcepcion)          return error(Response.Status.BAD_REQUEST, e.getMessage());
        return error(Response.Status.INTERNAL_SERVER_ERROR, e.getMessage());
    }

    private Response error(Response.Status status, String mensaje) {

        return Response.status(status).type(MediaType.TEXT_PLAIN).entity(mensaje).build();
    }
}
