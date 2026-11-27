package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import pe.edu.pucp.vizvall.bl.persona.MedicoGeneralBL;
import pe.edu.pucp.vizvall.bl.impl.persona.MedicoGeneralBLImpl;
import pe.edu.pucp.vizvall.model.enums.EspecialidadMedica;
import pe.edu.pucp.vizvall.model.persona.MedicoGeneral;


@Path("medicos-generales")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MedicoGeneralRS {

    private final MedicoGeneralBL bl = new MedicoGeneralBLImpl();

    // GET /medicos-generales (opcional ?especialidad=...)
    @GET
    public Response listar() {
        try {
            List<MedicoGeneral> lista = bl.listarTodos();
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

    // GET /medicos-generales/{id}
    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") int id) {
        try {
            MedicoGeneral obj = bl.obtenerPorId(id);
            if (obj == null) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        }
    }

    // GET /medicos-generales/especialidad/{especialidad}
    @GET
    @Path("especialidad/{especialidad}")
    public Response listarPorEspecialidad(@PathParam("especialidad") String especialidadStr) {
        try {
            EspecialidadMedica esp = EspecialidadMedica.valueOf(especialidadStr.trim().toUpperCase());
            List<MedicoGeneral> lista = bl.listarPorEspecialidad(esp);
            return Response.ok(lista).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Especialidad no válida: " + especialidadStr).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

    // POST /medicos-generales   (body: JSON)
    @POST
    public Response insertar(MedicoGeneral obj) {
        try {
            bl.insertar(obj);
            return Response.status(Response.Status.CREATED).entity(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // PUT /medicos-generales/{id}   (body: JSON)
    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") int id, MedicoGeneral obj) {
        try {
            if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
            obj.setId(id); // el id manda la URL, no el body
            bl.actualizar(obj);
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // DELETE /medicos-generales/{id}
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
