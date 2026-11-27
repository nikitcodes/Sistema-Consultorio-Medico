package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import pe.edu.pucp.vizvall.bl.atencion.HorarioDisponibilidadBL;
import pe.edu.pucp.vizvall.bl.impl.Pmedico.SolicitudLoteDTO;
import pe.edu.pucp.vizvall.bl.impl.atencion.HorarioDisponibilidadBLImpl;
import pe.edu.pucp.vizvall.model.P_medico.SolicitudGeneracion;
import pe.edu.pucp.vizvall.model.atencion.HorarioDisponibilidad;


@Path("horarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class HorarioDisponibilidadRS {

    private final HorarioDisponibilidadBL bl = new HorarioDisponibilidadBLImpl();

    // GET /horarios
    @GET
    public Response listar() {
        try {
            List<HorarioDisponibilidad> lista = bl.listarTodos();
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

    // GET /horarios/{id}
    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") int id) {
        try {
            HorarioDisponibilidad obj = bl.obtenerPorId(id);
            if (obj == null) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        }
    }

    // GET /horarios/disponibles?idMedico=...&fecha=YYYY-MM-DD
    @GET
    @Path("disponibles")
    public Response listarDisponibles(@QueryParam("idMedico") int idMedico,
                                      @QueryParam("fecha") String fechaStr) {
        if (idMedico <= 0 || fechaStr == null || fechaStr.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Debe proporcionar idMedico y fecha (YYYY-MM-DD)")
                    .build();
        }
        try {
            LocalDate fecha = LocalDate.parse(fechaStr.trim());
            List<HorarioDisponibilidad> lista = bl.listarDisponiblesPorMedicoYFecha(idMedico, fecha);
            return Response.ok(lista).build();
        } catch (java.time.format.DateTimeParseException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Formato de fecha inválido. Use YYYY-MM-DD")
                    .build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // GET /horarios/disponibles/medico/{idMedico}/fecha/{fecha}
    @GET
    @Path("disponibles/medico/{idMedico}/fecha/{fecha}")
    public Response listarDisponiblesPath(@PathParam("idMedico") int idMedico,
                                          @PathParam("fecha") String fechaStr) {
        try {
            LocalDate fecha = LocalDate.parse(fechaStr.trim());
            List<HorarioDisponibilidad> lista = bl.listarDisponiblesPorMedicoYFecha(idMedico, fecha);
            return Response.ok(lista).build();
        } catch (java.time.format.DateTimeParseException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Formato de fecha inválido. Use YYYY-MM-DD")
                    .build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // POST /horarios   (body: JSON)
    @POST
    public Response insertar(HorarioDisponibilidad obj) {
        try {
            bl.insertar(obj);
            return Response.status(Response.Status.CREATED).entity(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // PUT /horarios/{id}   (body: JSON)
    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") int id, HorarioDisponibilidad obj) {
        try {
            if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
            obj.setIdHorario(id); // el id manda la URL, no el body
            bl.actualizar(obj);
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // DELETE /horarios/{id}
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

    // POST /horarios/previsualizar   (body: SolicitudGeneracion)
    @POST
    @Path("previsualizar")
    public Response previsualizar(SolicitudGeneracion dto) {
        if (dto == null) return Response.status(Response.Status.BAD_REQUEST).build();
        try {
            return Response.ok(bl.previsualizarHorarios(dto)).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // POST /horarios/generar   (body: SolicitudGeneracion)
    @POST
    @Path("generar")
    public Response generar(SolicitudGeneracion dto) {
        if (dto == null) return Response.status(Response.Status.BAD_REQUEST).build();
        try {
            int n = bl.generarHorarios(dto);
            return Response.status(Response.Status.CREATED).entity(Map.of("franjasCreadas", n)).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // POST /horarios/lote   (body: SolicitudLoteDTO)
    @POST
    @Path("lote")
    public Response guardarLote(SolicitudLoteDTO dto) {
        if (dto == null) return Response.status(Response.Status.BAD_REQUEST).build();
        try {
            int n = bl.guardarFranjas(dto);
            return Response.status(Response.Status.CREATED).entity(Map.of("franjasCreadas", n)).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }
}
