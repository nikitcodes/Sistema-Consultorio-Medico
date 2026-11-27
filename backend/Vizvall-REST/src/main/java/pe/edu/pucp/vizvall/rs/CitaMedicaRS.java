package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import pe.edu.pucp.vizvall.bl.atencion.CitaMedicaBL;
import pe.edu.pucp.vizvall.bl.impl.atencion.CitaMedicaBLImpl;
import pe.edu.pucp.vizvall.model.atencion.CitaMedica;
import pe.edu.pucp.vizvall.model.enums.EstadoCita;
import pe.edu.pucp.vizvall.model.enums.MetodoPago;
import pe.edu.pucp.vizvall.model.pago.Pago;
import pe.edu.pucp.vizvall.model.persona.MedicoGeneral;
import pe.edu.pucp.vizvall.model.persona.Paciente;
import pe.edu.pucp.vizvall.model.servicio.ConsultaMedica;


@Path("citas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CitaMedicaRS {

    private final CitaMedicaBL bl = new CitaMedicaBLImpl();

    // GET /citas
    @GET
    public Response listar() {
        try {
            List<CitaMedica> lista = bl.listarTodos();
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

    // GET /citas/{id}
    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") int id) {
        try {
            CitaMedica obj = bl.obtenerPorId(id);
            if (obj == null) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        }
    }

    // POST /citas (body: JSON)
    @POST
    public Response insertar(CitaMedicaInputDTO dto) {
        if (dto == null) return Response.status(Response.Status.BAD_REQUEST).build();
        try {
            CitaMedica obj = dto.toModel();
            bl.insertar(obj);
            return Response.status(Response.Status.CREATED).entity(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // PUT /citas/{id} (body: JSON)
    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") int id, CitaMedicaInputDTO dto) {
        if (dto == null) return Response.status(Response.Status.BAD_REQUEST).build();
        try {
            if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
            CitaMedica obj = dto.toModel();
            obj.setIdCita(id); // el id de la URL tiene precedencia
            bl.actualizar(obj);
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // DELETE /citas/{id}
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

    // GET /citas/paciente/{idPaciente}/proxima
    @GET
    @Path("paciente/{idPaciente}/proxima")
    public Response obtenerProximaConfirmada(@PathParam("idPaciente") int idPaciente) {
        try {
            CitaMedica obj = bl.obtenerProximaConfirmada(idPaciente);
            if (obj == null) return Response.status(Response.Status.NO_CONTENT).build();
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        }
    }

    // POST /citas/reservar (body: JSON)
    @POST
    @Path("reservar")
    public Response reservar(ReservaCitaInputDTO dto) {
        if (dto == null) return Response.status(Response.Status.BAD_REQUEST).build();
        try {
            CitaMedica obj = bl.reservarCita(
                    dto.idPaciente,
                    dto.idHorario,
                    dto.metodoPago,
                    dto.referenciaOperacion,
                    dto.montoPagado
            );
            return Response.status(Response.Status.CREATED).entity(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // GET /citas/paciente/{idPaciente}
    @GET
    @Path("paciente/{idPaciente}")
    public Response listarPorPaciente(@PathParam("idPaciente") int idPaciente) {
        try {
            List<CitaMedica> lista = bl.listarPorPaciente(idPaciente);
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // GET /citas/paciente/{idPaciente}/procedimientos
    @GET
    @Path("paciente/{idPaciente}/procedimientos")
    public Response listarProcedimientosRealizados(@PathParam("idPaciente") int idPaciente) {
        try {
            List<CitaMedica> lista = bl.listarProcedimientosRealizados(idPaciente);
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // GET /citas/{id}/paciente/{idPaciente}
    @GET
    @Path("{id}/paciente/{idPaciente}")
    public Response obtenerPorIdYPaciente(@PathParam("id") int id, @PathParam("idPaciente") int idPaciente) {
        try {
            CitaMedica obj = bl.obtenerPorIdYPaciente(id, idPaciente);
            if (obj == null) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        }
    }


    public static class ReservaCitaInputDTO {
        public int idPaciente;
        public int idHorario;
        public MetodoPago metodoPago;
        public String referenciaOperacion;
        public double montoPagado;
    }


    public static class CitaMedicaInputDTO {
        public int idCita;
        public String codigoCita;
        public LocalDate fechaCita;
        public LocalTime horaCita;
        public EstadoCita estadoCita;
        public String observaciones;
        public IdRefDTO paciente;
        public IdRefDTO medico;
        public ServicioRefDTO servicioMedico;
        public PagoRefDTO pago;

        public static class IdRefDTO {
            public int id;
        }

        public static class ServicioRefDTO {
            public int idServicio;
        }

        public static class PagoRefDTO {
            public int idPago;
        }

        public CitaMedica toModel() {
            CitaMedica c = new CitaMedica();
            c.setIdCita(this.idCita);
            c.setCodigoCita(this.codigoCita != null && !this.codigoCita.isBlank()
                    ? this.codigoCita
                    : "CIT-" + (System.currentTimeMillis() % 100000));
            c.setFechaCita(this.fechaCita != null ? this.fechaCita : LocalDate.now());
            c.setHoraCita(this.horaCita != null ? this.horaCita : LocalTime.of(9, 0));
            c.setEstadoCita(this.estadoCita != null ? this.estadoCita : EstadoCita.PENDIENTE);
            c.setObservaciones(this.observaciones != null ? this.observaciones : "Cita gestionada en sistema");

            if (this.paciente != null && this.paciente.id > 0) {
                Paciente p = new Paciente();
                p.setId(this.paciente.id);
                c.setPaciente(p);
            }
            if (this.medico != null && this.medico.id > 0) {
                MedicoGeneral m = new MedicoGeneral();
                m.setId(this.medico.id);
                c.setMedico(m);
            }
            if (this.servicioMedico != null && this.servicioMedico.idServicio > 0) {
                ConsultaMedica s = new ConsultaMedica();
                s.setIdServicio(this.servicioMedico.idServicio);
                c.setServicioMedico(s);
            }
            if (this.pago != null && this.pago.idPago > 0) {
                Pago pg = new Pago();
                pg.setIdPago(this.pago.idPago);
                c.setPago(pg);
            }
            return c;
        }
    }
}
