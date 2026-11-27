package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import pe.edu.pucp.vizvall.bl.persona.PacienteBL;
import pe.edu.pucp.vizvall.bl.impl.persona.PacienteBLImpl;
import pe.edu.pucp.vizvall.model.persona.Paciente;


@Path("pacientes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PacienteRS {

    private final PacienteBL bl = new PacienteBLImpl();

    // GET /pacientes
    @GET
    public Response listar() {
        List<Paciente> lista = bl.listarPacientes();
        return Response.ok(lista).build();
    }

    // GET /pacientes/{id}
    @GET
    @Path("obtenerporID/{id}")
    public Response obtenerPorId(@PathParam("id") int id) {
        Paciente obj = bl.obtenerPorId(id);
        if (obj == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(obj).build();
    }

    // POST /pacientes   (body: JSON)
    @POST
    public Response insertar(Paciente obj) {
        bl.insertar(obj);
        return Response.status(Response.Status.CREATED).entity(obj).build();
    }

    // PUT /pacientes/{id}   (body: JSON)
    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") int id, Paciente obj) {
        if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
        obj.setId(id); // el id manda la URL, no el body
        bl.actualizar(obj);
        return Response.ok(obj).build();
    }

    // DELETE /pacientes/{id}
    @DELETE
    @Path("{id}")
    public Response eliminar(@PathParam("id") int id) {
        if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
        bl.eliminar(id);
        return Response.noContent().build();
    }
}
