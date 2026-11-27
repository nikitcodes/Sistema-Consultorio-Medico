package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pe.edu.pucp.vizvall.bl.impl.laboratorio.OrdenLaboratorioBLImpl;
import pe.edu.pucp.vizvall.bl.laboratorio.OrdenLaboratorioBL;
import pe.edu.pucp.vizvall.model.atencion.AtencionMedica;
import pe.edu.pucp.vizvall.model.enums.EstadoMuestra;
import pe.edu.pucp.vizvall.model.laboratorio.OrdenLaboratorio;
import pe.edu.pucp.vizvall.model.persona.MedicoGeneral;
import pe.edu.pucp.vizvall.model.persona.Paciente;
import pe.edu.pucp.vizvall.model.servicio.ExamenLaboratorio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Path("/ordenes-laboratorio")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrdenLaboratorioRS {

    private final OrdenLaboratorioBL ordenLaboratorioBL;

    public OrdenLaboratorioRS() {
        this.ordenLaboratorioBL = new OrdenLaboratorioBLImpl();
    }

    // 1. Listar todas (GET /ordenes-laboratorio u opcional ?idPaciente=...)
    @GET
    public Response listarTodos() {
        try {
            List<OrdenLaboratorio> lista = ordenLaboratorioBL.listarTodos();
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }

    // 2. Obtener por ID (GET /ordenes-laboratorio/{id})
    @GET
    @Path("/{id}")
    public Response obtenerPorId(@PathParam("id") int id) {
        try {
            OrdenLaboratorio orden = ordenLaboratorioBL.obtenerPorId(id);
            if (orden == null) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.ok(orden).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        }
    }

    // 3. Listar por paciente (GET /ordenes-laboratorio/paciente/{idPaciente})
    @GET
    @Path("/paciente/{idPaciente}")
    public Response listarPorPaciente(@PathParam("idPaciente") int idPaciente) {
        try {
            List<OrdenLaboratorio> lista = ordenLaboratorioBL.listarPorPaciente(idPaciente);
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        }
    }

    // 4. Obtener por código y paciente (GET /ordenes-laboratorio/codigo/{codigoOrden}/paciente/{idPaciente})
    @GET
    @Path("/codigo/{codigoOrden}/paciente/{idPaciente}")
    public Response obtenerPorCodigoYPaciente(@PathParam("codigoOrden") String codigoOrden,
                                             @PathParam("idPaciente") int idPaciente) {
        try {
            OrdenLaboratorio orden = ordenLaboratorioBL.obtenerPorCodigoYPaciente(codigoOrden, idPaciente);
            if (orden == null) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.ok(orden).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        }
    }

    // 5. Insertar / Registrar (POST /ordenes-laboratorio)
    @POST
    public Response insertar(OrdenLaboratorioInputDTO dto) {
        if (dto == null) return Response.status(Response.Status.BAD_REQUEST).build();
        try {
            OrdenLaboratorio orden = dto.toModel();
            ordenLaboratorioBL.insertar(orden);
            return Response.status(Response.Status.CREATED)
                    .entity(orden)
                    .build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        }
    }

    // 6. Actualizar (PUT /ordenes-laboratorio/{id})
    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") int id, OrdenLaboratorioInputDTO dto) {
        if (dto == null) return Response.status(Response.Status.BAD_REQUEST).build();
        try {
            OrdenLaboratorio orden = dto.toModel();
            orden.setIdOrden(id); // Aseguramos que el ID de la URL se asigne al objeto
            ordenLaboratorioBL.actualizar(orden);
            return Response.ok(orden).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        }
    }

    // 7. Eliminar (DELETE /ordenes-laboratorio/{id})
    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") int id) {
        try {
            ordenLaboratorioBL.eliminar(id);
            return Response.noContent().build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        }
    }


    public static class OrdenLaboratorioInputDTO {
        public int idOrden;
        public String codigoOrden;
        public IdRefDTO paciente;
        public IdRefDTO medicoSolicitante;
        public ExamenRefDTO examen;
        public EstadoMuestra estadoMuestra;
        public String rutaPdfResultado;
        public String fechaTomaMuestra;
        public String fechaResultado;
        public boolean entregadoImpreso;
        public AtencionRefDTO atencionMedica;

        public static class IdRefDTO {
            public int id;
        }

        public static class ExamenRefDTO {
            public int idServicio;
        }

        public static class AtencionRefDTO {
            public int idAtencion;
        }

        private static LocalDateTime parsearFecha(String valor) {
            if (valor == null || valor.isBlank()) return null;
            try {
                return LocalDateTime.parse(valor);
            } catch (Exception ignored) {
                try {
                    return LocalDate.parse(valor).atStartOfDay();
                } catch (Exception ignored2) {
                    return null;
                }
            }
        }

        public OrdenLaboratorio toModel() {
            OrdenLaboratorio o = new OrdenLaboratorio();
            o.setIdOrden(this.idOrden);
            o.setCodigoOrden(this.codigoOrden != null && !this.codigoOrden.isBlank()
                    ? this.codigoOrden
                    : "ORD-" + (System.currentTimeMillis() % 100000));
            o.setEstadoMuestra(this.estadoMuestra != null ? this.estadoMuestra : EstadoMuestra.PENDIENTE_TOMA);
            o.setRutaPdfResultado(this.rutaPdfResultado);
            LocalDateTime fechaToma = parsearFecha(this.fechaTomaMuestra);
            o.setFechaTomaMuestra(fechaToma != null ? fechaToma : LocalDateTime.now());
            o.setFechaResultado(parsearFecha(this.fechaResultado));
            o.setEntregadoImpreso(this.entregadoImpreso);

            if (this.paciente != null && this.paciente.id > 0) {
                Paciente p = new Paciente();
                p.setId(this.paciente.id);
                o.setPaciente(p);
            }
            if (this.medicoSolicitante != null && this.medicoSolicitante.id > 0) {
                MedicoGeneral m = new MedicoGeneral();
                m.setId(this.medicoSolicitante.id);
                o.setMedicoSolicitante(m);
            }
            if (this.examen != null && this.examen.idServicio > 0) {
                ExamenLaboratorio ex = new ExamenLaboratorio();
                ex.setIdServicio(this.examen.idServicio);
                o.setExamen(ex);
            }
            if (this.atencionMedica != null && this.atencionMedica.idAtencion > 0) {
                AtencionMedica a = new AtencionMedica();
                a.setIdAtencion(this.atencionMedica.idAtencion);
                o.setAtencionMedica(a);
            }
            return o;
        }
    }
}
