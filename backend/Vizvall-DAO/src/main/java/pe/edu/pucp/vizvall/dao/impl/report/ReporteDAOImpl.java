package pe.edu.pucp.vizvall.dao.impl.report;

import pe.edu.pucp.vizvall.dao.reporte.ReporteDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.TipoServicio;
import pe.edu.pucp.vizvall.model.reporte.ItemReporteVenta;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReporteDAOImpl implements ReporteDAO {

    @Override
    public List<ItemReporteVenta> listarVentas(LocalDate fechaInicio, LocalDate fechaFin) throws SQLException {
        String sql = "{call sp_reporte_ventas_listar(?,?)}";
        Connection con = TransactionContext.getConnection();
        List<ItemReporteVenta> items = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setObject(1, fechaInicio);
            cs.setObject(2, fechaFin);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    ItemReporteVenta item = new ItemReporteVenta(
                            rs.getString("codigo_transaccion"),
                            rs.getString("nombre_servicio"),
                            TipoServicio.valueOf(rs.getString("tipo_servicio")),
                            rs.getString("especialidad"),
                            rs.getDouble("monto_facturado"),
                            rs.getDouble("ganancia_centro_medico"),
                            rs.getDouble("costo_operativo_pago_medico"),
                            rs.getObject("fecha", LocalDate.class));
                    items.add(item);
                }
            }
        }
        return items;
    }
}
