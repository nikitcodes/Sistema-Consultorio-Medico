package pe.edu.pucp.vizvall.dao.pago;

import pe.edu.pucp.vizvall.model.enums.MetodoPago;
import pe.edu.pucp.vizvall.model.pago.InfoPagoClinica;

import java.sql.SQLException;
import java.util.List;

public interface InfoPagoClinicaDAO {
    List<InfoPagoClinica> listar() throws SQLException;
    InfoPagoClinica obtenerPorMetodo(MetodoPago metodo) throws SQLException;
}
