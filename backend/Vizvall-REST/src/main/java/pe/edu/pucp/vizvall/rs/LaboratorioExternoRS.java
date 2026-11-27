package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.vizvall.bl.impl.laboratorio.LaboratorioExternoBLImpl;
import pe.edu.pucp.vizvall.bl.laboratorio.LaboratorioExternoBL;
import pe.edu.pucp.vizvall.model.laboratorio.LaboratorioExterno;

import java.util.List;

@Path("/laboratorios-externos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LaboratorioExternoRS {

    private final LaboratorioExternoBL laboratorioExternoBL;

    public LaboratorioExternoRS() {
        this.laboratorioExternoBL = new LaboratorioExternoBLImpl();
    }

    // 1. Listar todos (GET /api/laboratorios-externos)
    @GET
    public Response listarTodos() {
        try {
            List<LaboratorioExterno> lista = laboratorioExternoBL.listarTodos();
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }

    // 2. Obtener por ID (GET /api/laboratorios-externos/{id})
    @GET
    @Path("/{id}")
    public Response obtenerPorId(@PathParam("id") int id) {
        try {
            LaboratorioExterno lab = laboratorioExternoBL.obtenerPorId(id);
            return Response.ok(lab).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        }
    }

    // 3. Insertar / Registrar (POST /api/laboratorios-externos)
    @POST
    public Response insertar(LaboratorioExterno lab) {
        try {
            laboratorioExternoBL.insertar(lab);
            return Response.status(Response.Status.CREATED)
                    .entity("Laboratorio externo registrado correctamente")
                    .build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        }
    }

    // 4. Actualizar (PUT /api/laboratorios-externos/{id})
    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") int id, LaboratorioExterno lab) {
        lab.setID(id); // Aseguramos que el ID de la URL se asigne al objeto
        try {
            laboratorioExternoBL.actualizar(lab);
            return Response.ok("Laboratorio externo actualizado correctamente").build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        }
    }

    // 5. Eliminar (DELETE /api/laboratorios-externos/{id})
    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") int id) {
        try {
            laboratorioExternoBL.eliminar(id);
            return Response.ok("Laboratorio externo eliminado correctamente").build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        }
    }
}