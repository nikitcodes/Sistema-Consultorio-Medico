package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import pe.edu.pucp.vizvall.bl.atencion.DiagnosticoAtencionBL;
import pe.edu.pucp.vizvall.bl.impl.atencion.DiagnosticoAtencionBLImpl;
import pe.edu.pucp.vizvall.model.atencion.DiagnosticoAtencion;


@Path("diagnosticos-atencion")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DiagnosticoAtencionRS {

    private final DiagnosticoAtencionBL bl = new DiagnosticoAtencionBLImpl();

    // GET /diagnosticos-atencion (opcional ?idAtencion=...)
    @GET
    public Response listar() {
        try {
            List<DiagnosticoAtencion> lista = bl.listarTodos();
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

    // GET /diagnosticos-atencion/{id}
    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") int id) {
        try {
            DiagnosticoAtencion obj = bl.obtenerPorId(id);
            if (obj == null) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        }
    }

    // GET /diagnosticos-atencion/atencion/{idAtencion}
    @GET
    @Path("atencion/{idAtencion}")
    public Response listarPorAtencion(@PathParam("idAtencion") int idAtencion) {
        try {
            List<DiagnosticoAtencion> lista = bl.listarPorAtencion(idAtencion);
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // POST /diagnosticos-atencion   (body: JSON)
    @POST
    public Response insertar(DiagnosticoAtencion obj) {
        try {
            bl.insertar(obj);
            return Response.status(Response.Status.CREATED).entity(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // PUT /diagnosticos-atencion/{id}   (body: JSON)
    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") int id, DiagnosticoAtencion obj) {
        try {
            if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
            obj.setIdDiagnosticoAtencion(id); // el id manda la URL
            bl.actualizar(obj);
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // DELETE /diagnosticos-atencion/{id}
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
