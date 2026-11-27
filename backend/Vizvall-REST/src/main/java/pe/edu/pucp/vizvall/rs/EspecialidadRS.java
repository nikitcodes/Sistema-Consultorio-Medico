package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import pe.edu.pucp.vizvall.bl.atencion.EspecialidadBL;
import pe.edu.pucp.vizvall.bl.impl.atencion.EspecialidadBLImpl;
import pe.edu.pucp.vizvall.model.enums.EspecialidadMedica;


@Path("especialidades")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EspecialidadRS {

    private final EspecialidadBL bl = new EspecialidadBLImpl();

    // GET /especialidades
    @GET
    public Response listarDisponibles() {
        try {
            List<EspecialidadMedica> lista = bl.listarDisponibles();
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }
}
