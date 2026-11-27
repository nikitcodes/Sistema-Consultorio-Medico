package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.vizvall.bl.atencion.MedicamentoRecetadoBL;
import pe.edu.pucp.vizvall.bl.impl.atencion.MedicamentoRecetadoBLImpl;
import pe.edu.pucp.vizvall.model.atencion.MedicamentoRecetado;


@Path("recetas/{idReceta}/medicamentos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MedicamentoRecetadoRS {

    private final MedicamentoRecetadoBL bl = new MedicamentoRecetadoBLImpl();

    @GET
    public Response listar(@PathParam("idReceta") int idReceta) {
        return Response.ok(bl.listarPorReceta(idReceta)).build();
    }

    @POST
    public Response insertar(@PathParam("idReceta") int idReceta, MedicamentoRecetado obj) {
        bl.insertar(idReceta, obj);
        return Response.status(Response.Status.CREATED).entity(obj).build();
    }

    @PUT
    public Response actualizar(@PathParam("idReceta") int idReceta, MedicamentoRecetado obj) {
        bl.actualizar(idReceta, obj);
        return Response.ok(obj).build();
    }

    @DELETE
    @Path("{idMedicamento}")
    public Response eliminar(@PathParam("idReceta") int idReceta,
                             @PathParam("idMedicamento") int idMedicamento) {
        bl.eliminar(idReceta, idMedicamento);
        return Response.noContent().build();
    }
}
