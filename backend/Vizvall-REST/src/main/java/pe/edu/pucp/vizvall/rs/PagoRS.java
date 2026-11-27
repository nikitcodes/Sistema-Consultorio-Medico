package pe.edu.pucp.vizvall.rs;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import pe.edu.pucp.vizvall.bl.pago.PagoBL;
import pe.edu.pucp.vizvall.bl.impl.pago.PagoBLImpl;
import pe.edu.pucp.vizvall.model.enums.EstadoPago;
import pe.edu.pucp.vizvall.model.enums.MetodoPago;
import pe.edu.pucp.vizvall.model.enums.RazonCasoPago;
import pe.edu.pucp.vizvall.model.pago.InfoPagoClinica;
import pe.edu.pucp.vizvall.model.pago.Pago;


@Path("pagos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PagoRS {

    private final PagoBL bl = new PagoBLImpl();

    // GET /pagos
    @GET
    public Response listar() {
        try {
            List<Pago> lista = bl.listarTodos();
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

    // GET /pagos/{id}
    @GET
    @Path("{id}")
    public Response obtenerPorId(@PathParam("id") int id) {
        try {
            Pago obj = bl.obtenerPorId(id);
            if (obj == null) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        }
    }

    // GET /pagos/estado/{estado}
    @GET
    @Path("estado/{estado}")
    public Response listarPorEstado(@PathParam("estado") EstadoPago estado) {
        try {
            List<Pago> lista = bl.listarPorEstado(estado);
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // GET /pagos/verificacion (bandeja de pagos pendientes de validación por admin)
    @GET
    @Path("verificacion")
    public Response listarPendientesVerificacion() {
        try {
            List<Pago> lista = bl.listarPendientesVerificacion();
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

    // GET /pagos/por-reembolsar (bandeja POR_REEMBOLSAR para devolución)
    @GET
    @Path("por-reembolsar")
    public Response listarBandejaPorReembolsar() {
        try {
            List<Pago> lista = bl.listarBandejaPorReembolsar();
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

    // GET /pagos/estancados?minutos=120 (proceso periódico / monitoreo de solicitudes sin atender)
    @GET
    @Path("estancados")
    public Response listarPagosEstancados(@QueryParam("minutos") @DefaultValue("120") int minutos) {
        try {
            List<Pago> lista = bl.listarPagosEstancados(minutos);
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

    // GET /pagos/info-clinica (números oficiales a los que yapear/plinear y políticas de devolución)
    @GET
    @Path("info-clinica")
    public Response listarInfoClinica() {
        try {
            List<InfoPagoClinica> lista = bl.listarInfoPagoClinica();
            return Response.ok(lista).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

    // GET /pagos/info-clinica/{metodo}
    @GET
    @Path("info-clinica/{metodo}")
    public Response obtenerInfoClinicaPorMetodo(@PathParam("metodo") MetodoPago metodo) {
        try {
            InfoPagoClinica info = bl.obtenerInfoPagoClinica(metodo);
            return Response.ok(info).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND).entity(e.getMessage()).build();
        }
    }

    // POST /pagos/{id}/evidencia (paciente registra o corrige evidencia de pago)
    @POST
    @Path("{id}/evidencia")
    public Response registrarEvidencia(@PathParam("id") int id, EvidenciaPagoInputDTO dto) {
        if (dto == null) return Response.status(Response.Status.BAD_REQUEST).build();
        try {
            Pago resultado = bl.registrarEvidenciaPago(
                    id,
                    dto.referenciaOperacion,
                    dto.comprobanteUrl,
                    dto.comprobanteHash
            );
            return Response.ok(resultado).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // POST /pagos/{id}/validar-admin (admin aprueba pago total, adelanto, o rechaza con motivo obligatorio)
    @POST
    @Path("{id}/validar-admin")
    public Response validarPagoAdmin(@PathParam("id") int id, ValidarPagoAdminInputDTO dto) {
        if (dto == null) return Response.status(Response.Status.BAD_REQUEST).build();
        try {
            Pago resultado = bl.validarPagoAdmin(
                    id,
                    dto.idAdmin,
                    dto.nuevoEstado,
                    dto.razonCaso,
                    dto.nota,
                    dto.montoAprobado
            );
            return Response.ok(resultado).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // POST /pagos/{id}/reembolsar (registro de ejecución de devolución)
    @POST
    @Path("{id}/reembolsar")
    public Response procesarReembolso(@PathParam("id") int id, ReembolsoInputDTO dto) {
        if (dto == null) return Response.status(Response.Status.BAD_REQUEST).build();
        try {
            Pago resultado = bl.procesarReembolso(id, dto.idAdmin, dto.monto, dto.nota);
            return Response.ok(resultado).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // POST /pagos (body: JSON)
    @POST
    public Response insertar(Pago obj) {
        try {
            bl.insertar(obj);
            return Response.status(Response.Status.CREATED).entity(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // PUT /pagos/{id} (body: JSON)
    @PUT
    @Path("{id}")
    public Response actualizar(@PathParam("id") int id, Pago obj) {
        try {
            if (bl.obtenerPorId(id) == null) return Response.status(Response.Status.NOT_FOUND).build();
            obj.setIdPago(id);
            bl.actualizar(obj);
            return Response.ok(obj).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    // DELETE /pagos/{id}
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


    public static class EvidenciaPagoInputDTO {
        public String referenciaOperacion;
        public String comprobanteUrl;
        public String comprobanteHash;
    }

    public static class ValidarPagoAdminInputDTO {
        public int idAdmin;
        public EstadoPago nuevoEstado;
        public RazonCasoPago razonCaso;
        public String nota;
        public Double montoAprobado;
    }

    public static class ReembolsoInputDTO {
        public int idAdmin;
        public double monto;
        public String nota;
    }
}
