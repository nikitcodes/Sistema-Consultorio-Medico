package pe.edu.pucp.vizvall.dao.impl.atencion;

import pe.edu.pucp.vizvall.dao.atencion.DiagnosticoCie10DAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.DiagnosticoCie10;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class DiagnosticoCie10DAOImpl implements DiagnosticoCie10DAO {
    @Override
    public List<DiagnosticoCie10> listar() throws SQLException {
        String sql = "{call sp_diagnostico_cie10_listar()}";
        Connection con = TransactionContext.getConnection();
        List<DiagnosticoCie10> diagnosticos = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                DiagnosticoCie10 diag = new DiagnosticoCie10(rs.getInt("id"),rs.getString("codigo"),rs.getString("descripcion"),rs.getString("categoria"));
                diagnosticos.add(diag);
            }
        }
        return diagnosticos;

    }

    @Override
    public DiagnosticoCie10 encontrarPorID(Integer id) throws SQLException {
        String sql = "{call sp_diagnostico_cie10_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        DiagnosticoCie10 diag = null;

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    diag =  new DiagnosticoCie10(rs.getInt("id"),rs.getString("codigo"),rs.getString("descripcion"),rs.getString("categoria"));
                }
            }
        }
        return diag;

    }

    @Override
    public void insertar(DiagnosticoCie10 diag) throws SQLException {
        String sql = "{call sp_diagnostico_cie10_insertar(?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, diag.getCodigo());
            cs.setString(2, diag.getDescripcion());
            cs.setString(3, diag.getCategoria());
            cs.registerOutParameter(4, Types.INTEGER);
            cs.execute();
            diag.setId(cs.getInt(4));
        }
    }

    @Override
    public void actualizar(DiagnosticoCie10 modelo) throws SQLException {
        String sql = "{call sp_diagnostico_cie10_modificar(?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getId());
            cs.setString(2, modelo.getCodigo());
            cs.setString(3, modelo.getDescripcion());
            cs.setString(4, modelo.getCategoria());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_diagnostico_cie10_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
    }
}