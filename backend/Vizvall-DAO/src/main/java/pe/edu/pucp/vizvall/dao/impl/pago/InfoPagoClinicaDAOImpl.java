package pe.edu.pucp.vizvall.dao.impl.pago;

import pe.edu.pucp.vizvall.dao.pago.InfoPagoClinicaDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.MetodoPago;
import pe.edu.pucp.vizvall.model.pago.InfoPagoClinica;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InfoPagoClinicaDAOImpl implements InfoPagoClinicaDAO {

    private void llenar(ResultSet rs, InfoPagoClinica info) throws SQLException {
        info.setId(rs.getInt("id"));
        info.setMetodoPago(MetodoPago.valueOf(rs.getString("metodo_pago")));
        info.setTitular(rs.getString("titular"));
        info.setNumeroOCuenta(rs.getString("numero_o_cuenta"));
        info.setBanco(rs.getString("banco"));
        info.setInstrucciones(rs.getString("instrucciones"));
        info.setPoliticaDevolucion(rs.getString("politica_devolucion"));
        info.setActivo(rs.getBoolean("activo"));
    }

    @Override
    public List<InfoPagoClinica> listar() throws SQLException {
        String sql = "{call sp_info_pago_clinica_listar()}";
        Connection con = TransactionContext.getConnection();
        List<InfoPagoClinica> lista = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                InfoPagoClinica info = new InfoPagoClinica();
                llenar(rs, info);
                lista.add(info);
            }
        }
        return lista;
    }

    @Override
    public InfoPagoClinica obtenerPorMetodo(MetodoPago metodo) throws SQLException {
        String sql = "{call sp_info_pago_clinica_obtener_por_metodo(?)}";
        Connection con = TransactionContext.getConnection();
        InfoPagoClinica info = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, metodo.name());
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    info = new InfoPagoClinica();
                    llenar(rs, info);
                }
            }
        }
        return info;
    }
}
