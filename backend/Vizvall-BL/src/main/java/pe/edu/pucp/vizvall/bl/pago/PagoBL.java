package pe.edu.pucp.vizvall.bl.pago;

import pe.edu.pucp.vizvall.model.enums.EstadoPago;
import pe.edu.pucp.vizvall.model.enums.MetodoPago;
import pe.edu.pucp.vizvall.model.enums.RazonCasoPago;
import pe.edu.pucp.vizvall.model.pago.InfoPagoClinica;
import pe.edu.pucp.vizvall.model.pago.Pago;

import java.util.List;

public interface PagoBL {
    List<Pago> listarTodos();
    Pago obtenerPorId(int id);
    void insertar(Pago pago);
    void actualizar(Pago pago);
    void eliminar(int id);

    Pago registrarEvidenciaPago(int idPago, String referenciaOperacion, String comprobanteUrl, String comprobanteHash);

    Pago validarPagoAdmin(int idPago, int idAdmin, EstadoPago nuevoEstado, RazonCasoPago razonCaso, String nota, Double montoAprobado);

    Pago procesarReembolso(int idPago, int idAdmin, double monto, String nota);

    List<Pago> listarPorEstado(EstadoPago estado);
    List<Pago> listarPendientesVerificacion();
    List<Pago> listarBandejaPorReembolsar();
    List<Pago> listarPagosEstancados(int minutosLimite);

    List<InfoPagoClinica> listarInfoPagoClinica();
    InfoPagoClinica obtenerInfoPagoClinica(MetodoPago metodo);
}
