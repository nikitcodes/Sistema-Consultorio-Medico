package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import pe.edu.pucp.vizvall.bl.atencion.TriajeBL;
import pe.edu.pucp.vizvall.bl.impl.atencion.TriajeBLImpl;
import pe.edu.pucp.vizvall.model.atencion.Triaje;


@Path("triajes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TriajeRS {

    private final TriajeBL bl = new TriajeBLImpl();

    // GET /triajes
    @GET
    public Response listar() {
        List<Triaje> lista = bl.listarTodos();
        return Response.ok(lista).build();
    }

    // GET /triajes/{id}
    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") int id) {
        Triaje obj = bl.obtenerPorId(id);
        if (obj == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(obj).build();
    }

    // POST /triajes   (body: JSON)
    @POST
    public Response insertar(Triaje obj) {
        bl.insertar(obj);
        return Response.status(Response.Status.CREATED).entity(obj).build();
    }

    // PUT /triajes/{id}   (body: JSON)
    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") int id, Triaje obj) {
        if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
        obj.setIdTriaje(id); // el id manda la URL, no el body
        bl.actualizar(obj);
        return Response.ok(obj).build();
    }

    // DELETE /triajes/{id}
    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") int id) {
        if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
        bl.eliminar(id);
        return Response.noContent().build();
    }
}
