package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import pe.edu.pucp.vizvall.bl.servicio.ConsultaMedicaBL;
import pe.edu.pucp.vizvall.bl.impl.servicio.ConsultaMedicaBLImpl;
import pe.edu.pucp.vizvall.model.servicio.ConsultaMedica;


@Path("consultas-medicas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ConsultaMedicaRS {

    private final ConsultaMedicaBL bl = new ConsultaMedicaBLImpl();

    // GET /consultas-medicas (opcional ?idMedico=...)
    @GET
    public Response listar() {
        try {
            List<ConsultaMedica> lista = bl.listarTodos();
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

    // GET /consultas-medicas/{id}
    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") int id) {
        try {
            ConsultaMedica obj = bl.obtenerPorId(id);
            if (obj == null) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        }
    }

    // GET /consultas-medicas/medico/{idMedico}
    @GET
    @Path("medico/{idMedico}")
    public Response obtenerPorMedico(@PathParam("idMedico") int idMedico) {
        try {
            ConsultaMedica obj = bl.obtenerPorMedico(idMedico);
            if (obj == null) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        }
    }

    // POST /consultas-medicas   (body: JSON)
    @POST
    public Response insertar(ConsultaMedica obj) {
        try {
            bl.insertar(obj);
            return Response.status(Response.Status.CREATED).entity(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // PUT /consultas-medicas/{id}   (body: JSON)
    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") int id, ConsultaMedica obj) {
        try {
            if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
            obj.setIdServicio(id); // el id de la URL manda
            bl.actualizar(obj);
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // DELETE /consultas-medicas/{id}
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
