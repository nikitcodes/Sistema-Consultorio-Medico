package pe.edu.pucp.vizvall.dao.pago;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.enums.EstadoPago;
import pe.edu.pucp.vizvall.model.enums.MetodoPago;
import pe.edu.pucp.vizvall.model.pago.Pago;

import java.sql.SQLException;
import java.util.List;

public interface PagoDAO extends DAO<Pago, Integer> {
    List<Pago> listar() throws SQLException;
    Pago encontrarPorID(Integer id) throws SQLException;
    void insertar(Pago pago) throws SQLException;
    void actualizar(Pago pago) throws SQLException;
    void eliminar(Integer id) throws SQLException;

    List<Pago> listarPorEstado(EstadoPago estado) throws SQLException;
    Pago encontrarPorMetodoYReferencia(MetodoPago metodo, String referencia) throws SQLException;
    Pago encontrarPorHashComprobante(String hash) throws SQLException;
}
