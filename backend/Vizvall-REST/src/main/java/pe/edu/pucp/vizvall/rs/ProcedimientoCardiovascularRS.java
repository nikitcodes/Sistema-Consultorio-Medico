package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import pe.edu.pucp.vizvall.bl.servicio.ProcedimientoCardiovascularBL;
import pe.edu.pucp.vizvall.bl.impl.servicio.ProcedimientoCardiovascularBLImpl;
import pe.edu.pucp.vizvall.model.servicio.ProcedimientoCardiovascular;


@Path("servicios/cardiovascular")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProcedimientoCardiovascularRS {

    private final ProcedimientoCardiovascularBL bl = new ProcedimientoCardiovascularBLImpl();

    // GET /servicios/cardiovascular
    @GET
    public Response listar() {
        List<ProcedimientoCardiovascular> lista = bl.listarTodos();
        return Response.ok(lista).build();
    }

    // GET /servicios/cardiovascular/{id}
    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") int id) {
        ProcedimientoCardiovascular obj = bl.obtenerPorId(id);
        if (obj == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(obj).build();
    }

    // POST /servicios/cardiovascular   (body: JSON)
    @POST
    public Response insertar(ProcedimientoCardiovascular obj) {
        bl.insertar(obj);
        return Response.status(Response.Status.CREATED).entity(obj).build();
    }

    // PUT /servicios/cardiovascular/{id}   (body: JSON)
    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") int id, ProcedimientoCardiovascular obj) {
        if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
        obj.setIdServicio(id); // el id manda la URL, no el body
        bl.actualizar(obj);
        return Response.ok(obj).build();
    }

    // DELETE /servicios/cardiovascular/{id}
    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") int id) {
        if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
        bl.eliminar(id);
        return Response.noContent().build();
    }
}
