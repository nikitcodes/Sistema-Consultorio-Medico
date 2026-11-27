package pe.edu.pucp.vizvall.dao.impl.laboratorio;

import pe.edu.pucp.vizvall.dao.laboratorio.LaboratorioExternoDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.laboratorio.LaboratorioExterno;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LaboratorioExternoDAOImpl implements LaboratorioExternoDAO {

    public void llenar(ResultSet rs, LaboratorioExterno lab) throws SQLException {
        lab.setID(rs.getInt("id"));
        lab.setRUC(rs.getString("ruc"));
        lab.setRazonSocial(rs.getString("razon_social"));
        lab.setDireccion(rs.getString("direccion"));
        lab.setTelefono(rs.getString("telefono"));
        lab.setEsProveedorExclusivo(rs.getBoolean("es_proveedor_exclusivo"));
    }


    @Override
    public List<LaboratorioExterno> listar() throws SQLException {
        String sql = "{call sp_laboratorio_externo_listar()}";
        Connection con = TransactionContext.getConnection();
        List<LaboratorioExterno> laboratorios = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                LaboratorioExterno lab = new LaboratorioExterno();
                llenar(rs, lab);
                laboratorios.add(lab);
            }
        }
        return laboratorios;
    }


    @Override
    public LaboratorioExterno encontrarPorID(Integer id) throws SQLException {
        String sql = "{call sp_laboratorio_externo_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        LaboratorioExterno lab = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    lab = new LaboratorioExterno();
                    llenar(rs, lab);
                }
            }
        }
        return lab;
    }

    @Override
    public void insertar(LaboratorioExterno laboratorioExterno) throws SQLException {
        String sql = "{call sp_laboratorio_externo_insertar(?,?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, laboratorioExterno.getRUC());
            cs.setString(2, laboratorioExterno.getRazonSocial());
            cs.setString(3, laboratorioExterno.getDireccion());
            cs.setString(4, laboratorioExterno.getTelefono());
            cs.setBoolean(5, laboratorioExterno.getEsProveedorExclusivo());
            cs.registerOutParameter(6, Types.INTEGER);
            cs.execute();
            laboratorioExterno.setID(cs.getInt(6));
        }
    }

    @Override
    public void actualizar(LaboratorioExterno laboratorioExterno) throws SQLException {
        String sql = "{call sp_laboratorio_externo_modificar(?,?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, laboratorioExterno.getID());
            cs.setString(2, laboratorioExterno.getRUC());
            cs.setString(3, laboratorioExterno.getRazonSocial());
            cs.setString(4, laboratorioExterno.getDireccion());
            cs.setString(5, laboratorioExterno.getTelefono());
            cs.setBoolean(6, laboratorioExterno.getEsProveedorExclusivo());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_laboratorio_externo_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
    }
}
