package pe.edu.pucp.vizvall.dao.reporte;

import pe.edu.pucp.vizvall.model.reporte.ItemReporteVenta;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface ReporteDAO {
    List<ItemReporteVenta> listarVentas(LocalDate fechaInicio, LocalDate fechaFin) throws SQLException;
}
