package pe.edu.pucp.vizvall.dao.impl.pago;

import pe.edu.pucp.vizvall.dao.pago.PagoDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.EstadoPago;
import pe.edu.pucp.vizvall.model.enums.MetodoPago;
import pe.edu.pucp.vizvall.model.enums.RazonCasoPago;
import pe.edu.pucp.vizvall.model.pago.Pago;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PagoDAOImpl implements PagoDAO {

    public void llenar(ResultSet rs, Pago pago) throws SQLException {
        pago.setIdPago(rs.getInt("id"));
        pago.setCodigoTransaccion(rs.getString("codigo_transaccion"));
        pago.setMontoTotal(rs.getDouble("monto_total"));
        pago.setMontoReserva(rs.getDouble("monto_reserva"));
        pago.setMontoDescuento(rs.getDouble("monto_descuento"));
        pago.setMetodoPago(MetodoPago.valueOf(rs.getString("metodo_pago")));
        pago.setEstadoPago(EstadoPago.valueOf(rs.getString("estado_pago")));
        pago.setReferenciaOperacion(rs.getString("referencia_operacion"));
        pago.setFechaPago(rs.getObject("fecha_pago", LocalDateTime.class));

        pago.setComprobanteHash(rs.getString("comprobante_hash"));
        pago.setComprobanteUrl(rs.getString("comprobante_url"));
        String razon = rs.getString("razon_caso");
        pago.setRazonCaso(razon != null ? RazonCasoPago.valueOf(razon) : RazonCasoPago.NINGUNO);
        pago.setFechaLimiteVerificacion(rs.getObject("fecha_limite_verificacion", LocalDateTime.class));
        int idAdmin = rs.getInt("admin_revisor_id");
        if (!rs.wasNull()) {
            pago.setAdminRevisorId(idAdmin);
        }
        pago.setFechaRevision(rs.getObject("fecha_revision", LocalDateTime.class));
        pago.setNotaRevision(rs.getString("nota_revision"));
        pago.setMontoReembolsado(rs.getDouble("monto_reembolsado"));
        pago.setFechaReembolso(rs.getObject("fecha_reembolso", LocalDateTime.class));
    }

    @Override
    public List<Pago> listar() throws SQLException {
        String sql = "{call sp_pago_listar()}";
        Connection con = TransactionContext.getConnection();
        List<Pago> pagos = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                Pago pago = new Pago();
                llenar(rs, pago);
                pagos.add(pago);
            }
        }
        return pagos;
    }

    @Override
    public Pago encontrarPorID(Integer id) throws SQLException {
        String sql = "{call sp_pago_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        Pago pago = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    pago = new Pago();
                    llenar(rs, pago);
                }
            }
        }
        return pago;
    }

    @Override
    public void insertar(Pago pago) throws SQLException {
        String sql = "{call sp_pago_insertar(?,?,?,?,?,?,?,?,?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, pago.getCodigoTransaccion());
            cs.setDouble(2, pago.getMontoTotal());
            cs.setDouble(3, pago.getMontoReserva());
            cs.setDouble(4, pago.getMontoDescuento());
            cs.setString(5, pago.getMetodoPago().name());
            cs.setString(6, pago.getEstadoPago().name());
            cs.setString(7, pago.getReferenciaOperacion());
            cs.setString(8, pago.getComprobanteHash());
            cs.setString(9, pago.getComprobanteUrl());
            cs.setString(10, pago.getRazonCaso() != null ? pago.getRazonCaso().name() : RazonCasoPago.NINGUNO.name());
            cs.setObject(11, pago.getFechaPago());
            cs.setObject(12, pago.getFechaLimiteVerificacion());
            cs.registerOutParameter(13, Types.INTEGER);
            cs.execute();
            pago.setIdPago(cs.getInt(13));
        }
    }

    @Override
    public void actualizar(Pago pago) throws SQLException {
        String sql = "{call sp_pago_modificar(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, pago.getIdPago());
            cs.setString(2, pago.getCodigoTransaccion());
            cs.setDouble(3, pago.getMontoTotal());
            cs.setDouble(4, pago.getMontoReserva());
            cs.setDouble(5, pago.getMontoDescuento());
            cs.setString(6, pago.getMetodoPago().name());
            cs.setString(7, pago.getEstadoPago().name());
            cs.setString(8, pago.getReferenciaOperacion());
            cs.setString(9, pago.getComprobanteHash());
            cs.setString(10, pago.getComprobanteUrl());
            cs.setString(11, pago.getRazonCaso() != null ? pago.getRazonCaso().name() : RazonCasoPago.NINGUNO.name());
            cs.setObject(12, pago.getFechaPago());
            cs.setObject(13, pago.getFechaLimiteVerificacion());
            if (pago.getAdminRevisorId() != null) {
                cs.setInt(14, pago.getAdminRevisorId());
            } else {
                cs.setNull(14, Types.INTEGER);
            }
            cs.setObject(15, pago.getFechaRevision());
            cs.setString(16, pago.getNotaRevision());
            cs.setDouble(17, pago.getMontoReembolsado());
            cs.setObject(18, pago.getFechaReembolso());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_pago_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
    }

    @Override
    public List<Pago> listarPorEstado(EstadoPago estado) throws SQLException {
        String sql = "{call sp_pago_listar_por_estado(?)}";
        Connection con = TransactionContext.getConnection();
        List<Pago> pagos = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, estado.name());
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    Pago pago = new Pago();
                    llenar(rs, pago);
                    pagos.add(pago);
                }
            }
        }
        return pagos;
    }

    @Override
    public Pago encontrarPorMetodoYReferencia(MetodoPago metodo, String referencia) throws SQLException {
        String sql = "{call sp_pago_obtener_por_metodo_y_referencia(?,?)}";
        Connection con = TransactionContext.getConnection();
        Pago pago = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, metodo.name());
            cs.setString(2, referencia);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    pago = new Pago();
                    llenar(rs, pago);
                }
            }
        }
        return pago;
    }

    @Override
    public Pago encontrarPorHashComprobante(String hash) throws SQLException {
        String sql = "{call sp_pago_obtener_por_hash_comprobante(?)}";
        Connection con = TransactionContext.getConnection();
        Pago pago = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, hash);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    pago = new Pago();
                    llenar(rs, pago);
                }
            }
        }
        return pago;
    }
}
