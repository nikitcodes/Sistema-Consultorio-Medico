package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import pe.edu.pucp.vizvall.bl.persona.MedicoEspecialistaBL;
import pe.edu.pucp.vizvall.bl.impl.persona.MedicoEspecialistaBLImpl;
import pe.edu.pucp.vizvall.model.enums.EspecialidadMedica;
import pe.edu.pucp.vizvall.model.persona.MedicoEspecialista;


@Path("medicos-especialistas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MedicoEspecialistaRS {

    private final MedicoEspecialistaBL bl = new MedicoEspecialistaBLImpl();

    // GET /medicos-especialistas (opcional ?especialidad=...)
    @GET
    public Response listar() {
        try {
            List<MedicoEspecialista> lista = bl.listarTodos();
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

    // GET /medicos-especialistas/{id}
    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") int id) {
        try {
            MedicoEspecialista obj = bl.obtenerPorId(id);
            if (obj == null) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        }
    }

    // GET /medicos-especialistas/especialidad/{especialidad}
    @GET
    @Path("especialidad/{especialidad}")
    public Response listarPorEspecialidad(@PathParam("especialidad") String especialidadStr) {
        try {
            EspecialidadMedica esp = EspecialidadMedica.valueOf(especialidadStr.trim().toUpperCase());
            List<MedicoEspecialista> lista = bl.listarPorEspecialidad(esp);
            return Response.ok(lista).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Especialidad no válida: " + especialidadStr).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

    // POST /medicos-especialistas   (body: JSON)
    @POST
    public Response insertar(MedicoEspecialista obj) {
        try {
            bl.insertar(obj);
            return Response.status(Response.Status.CREATED).entity(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // PUT /medicos-especialistas/{id}   (body: JSON)
    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") int id, MedicoEspecialista obj) {
        try {
            if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
            obj.setId(id); // el id manda la URL, no el body
            bl.actualizar(obj);
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // DELETE /medicos-especialistas/{id}
    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") int id) {
        try {
            if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
            bl.eliminar(id);
            return Response.noContent().build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }
}
