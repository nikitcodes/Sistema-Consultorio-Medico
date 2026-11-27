package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import pe.edu.pucp.vizvall.bl.servicio.ExamenLaboratorioBL;
import pe.edu.pucp.vizvall.bl.impl.servicio.ExamenLaboratorioBLImpl;
import pe.edu.pucp.vizvall.model.servicio.ExamenLaboratorio;


@Path("servicios/laboratorio")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ExamenLaboratorioRS {

    private final ExamenLaboratorioBL bl = new ExamenLaboratorioBLImpl();

    // GET /servicios/laboratorio
    @GET
    public Response listar() {
        List<ExamenLaboratorio> lista = bl.listarTodos();
        return Response.ok(lista).build();
    }

    // GET /servicios/laboratorio/{id}
    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") int id) {
        ExamenLaboratorio obj = bl.obtenerPorId(id);
        if (obj == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(obj).build();
    }

    // POST /servicios/laboratorio   (body: JSON)
    @POST
    public Response insertar(ExamenLaboratorio obj) {
        bl.insertar(obj);
        return Response.status(Response.Status.CREATED).entity(obj).build();
    }

    // PUT /servicios/laboratorio/{id}   (body: JSON)
    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") int id, ExamenLaboratorio obj) {
        if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
        obj.setIdServicio(id); // el id manda la URL, no el body
        bl.actualizar(obj);
        return Response.ok(obj).build();
    }

    // DELETE /servicios/laboratorio/{id}
    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") int id) {
        if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
        bl.eliminar(id);
        return Response.noContent().build();
    }
}
