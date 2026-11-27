package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import pe.edu.pucp.vizvall.bl.persona.PersonalEnfermeriaBL;
import pe.edu.pucp.vizvall.bl.impl.persona.PersonalEnfermeriaBLImpl;
import pe.edu.pucp.vizvall.model.persona.PersonalEnfermeria;


@Path("enfermeras")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PersonalEnfermeriaRS {

    private final PersonalEnfermeriaBL bl = new PersonalEnfermeriaBLImpl();

    // GET /enfermeras
    @GET
    public Response listar() {
        List<PersonalEnfermeria> lista = bl.listarTodos();
        return Response.ok(lista).build();
    }

    // GET /enfermeras/{id}
    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") int id) {
        PersonalEnfermeria obj = bl.obtenerPorId(id);
        if (obj == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(obj).build();
    }

    // POST /enfermeras   (body: JSON)
    @POST
    public Response insertar(PersonalEnfermeria obj) {
        bl.insertar(obj);
        return Response.status(Response.Status.CREATED).entity(obj).build();
    }

    // PUT /enfermeras/{id}   (body: JSON)
    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") int id, PersonalEnfermeria obj) {
        if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
        obj.setId(id); // el id manda la URL, no el body
        bl.actualizar(obj);
        return Response.ok(obj).build();
    }

    // DELETE /enfermeras/{id}
    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") int id) {
        if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
        bl.eliminar(id);
        return Response.noContent().build();
    }
}
