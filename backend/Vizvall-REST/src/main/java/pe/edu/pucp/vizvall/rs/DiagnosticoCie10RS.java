package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import pe.edu.pucp.vizvall.bl.atencion.DiagnosticoCie10BL;
import pe.edu.pucp.vizvall.bl.impl.atencion.DiagnosticoCie10BLImpl;
import pe.edu.pucp.vizvall.model.atencion.DiagnosticoCie10;

@Path("diagnosticos-cie10")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DiagnosticoCie10RS {

    private final DiagnosticoCie10BL bl = new DiagnosticoCie10BLImpl();

    // GET /diagnosticos-cie10
    @GET
    public Response listar() {
        List<DiagnosticoCie10> lista = bl.listarTodos();
        return Response.ok(lista).build();
    }

    // GET /diagnosticos-cie10/{id}
    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") int id) {
        DiagnosticoCie10 obj = bl.obtenerPorId(id);
        if (obj == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(obj).build();
    }

    // POST /diagnosticos-cie10   (body: JSON)
    @POST
    public Response insertar(DiagnosticoCie10 obj) {
        bl.insertar(obj);
        return Response.status(Response.Status.CREATED).entity(obj).build();
    }

    // PUT /diagnosticos-cie10/{id}   (body: JSON)
    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") int id, DiagnosticoCie10 obj) {
        if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
        obj.setId(id); // el id manda la URL, no el body
        bl.actualizar(obj);
        return Response.ok(obj).build();
    }

    // DELETE /diagnosticos-cie10/{id}
    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") int id) {
        if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
        bl.eliminar(id);
        return Response.noContent().build();
    }
}
