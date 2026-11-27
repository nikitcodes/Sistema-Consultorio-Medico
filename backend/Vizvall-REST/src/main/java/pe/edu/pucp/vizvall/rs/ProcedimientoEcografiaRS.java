package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import pe.edu.pucp.vizvall.bl.servicio.ProcedimientoEcografiaBL;
import pe.edu.pucp.vizvall.bl.impl.servicio.ProcedimientoEcografiaBLImpl;
import pe.edu.pucp.vizvall.model.servicio.ProcedimientoEcografia;


@Path("servicios/ecografias")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProcedimientoEcografiaRS {

    private final ProcedimientoEcografiaBL bl = new ProcedimientoEcografiaBLImpl();

    // GET /servicios/ecografias
    @GET
    public Response listar() {
        List<ProcedimientoEcografia> lista = bl.listarTodos();
        return Response.ok(lista).build();
    }

    // GET /servicios/ecografias/{id}
    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") int id) {
        ProcedimientoEcografia obj = bl.obtenerPorId(id);
        if (obj == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(obj).build();
    }

    // POST /servicios/ecografias   (body: JSON)
    @POST
    public Response insertar(ProcedimientoEcografia obj) {
        bl.insertar(obj);
        return Response.status(Response.Status.CREATED).entity(obj).build();
    }

    // PUT /servicios/ecografias/{id}   (body: JSON)
    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") int id, ProcedimientoEcografia obj) {
        if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
        obj.setIdServicio(id); // el id manda la URL, no el body
        bl.actualizar(obj);
        return Response.ok(obj).build();
    }

    // DELETE /servicios/ecografias/{id}
    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") int id) {
        if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
        bl.eliminar(id);
        return Response.noContent().build();
    }
}
