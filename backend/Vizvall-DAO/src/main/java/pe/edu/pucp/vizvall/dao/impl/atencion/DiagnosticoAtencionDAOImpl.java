package pe.edu.pucp.vizvall.dao.impl.atencion;

import pe.edu.pucp.vizvall.dao.atencion.AtencionMedicaDAO;
import pe.edu.pucp.vizvall.dao.atencion.DiagnosticoAtencionDAO;
import pe.edu.pucp.vizvall.dao.atencion.DiagnosticoCie10DAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.AtencionMedica;
import pe.edu.pucp.vizvall.model.atencion.DiagnosticoAtencion;
import pe.edu.pucp.vizvall.model.atencion.DiagnosticoCie10;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DiagnosticoAtencionDAOImpl implements DiagnosticoAtencionDAO {


    private void llenar(ResultSet rs, DiagnosticoAtencion da) throws SQLException {
        da.setIdDiagnosticoAtencion(rs.getInt("id"));
        AtencionMedica atencion = new AtencionMedica();
        atencion.setIdAtencion(rs.getInt("atencion_id"));
        da.setAtencion(atencion);
        DiagnosticoCie10DAO cie10DAO = new DiagnosticoCie10DAOImpl();

        DiagnosticoCie10 diagnostico = cie10DAO.encontrarPorID(rs.getInt("diagnostico_id"));
        da.setDiagnostico(diagnostico);

        da.setObservaciones(rs.getString("observaciones"));
    }

    @Override
    public List<DiagnosticoAtencion> listar() throws SQLException {
        String sql = "{call sp_diagnostico_atencion_listar()}";
        List<DiagnosticoAtencion> lista = new ArrayList<>();
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                DiagnosticoAtencion da = new DiagnosticoAtencion();
                llenar(rs, da);
                lista.add(da);
            }
        }
        return lista;
    }

    @Override
    public List<DiagnosticoAtencion> listarPorAtencion(int idAtencion) throws SQLException {
        List<DiagnosticoAtencion> todos = listar();
        List<DiagnosticoAtencion> filtrados = new ArrayList<>();
        for (DiagnosticoAtencion da : todos) {
            if (da.getAtencion() != null && da.getAtencion().getIdAtencion() == idAtencion) {
                filtrados.add(da);
            }
        }
        return filtrados;
    }

    @Override
    public DiagnosticoAtencion encontrarPorID(Integer id) throws SQLException {
        String sql = "{call sp_diagnostico_atencion_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        DiagnosticoAtencion da = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    da = new DiagnosticoAtencion();
                    llenar(rs, da);
                }
            }
        }
        return da;
    }

    @Override
    public void insertar(DiagnosticoAtencion modelo) throws SQLException {
        String sql = "{call sp_diagnostico_atencion_insertar(?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getAtencion().getIdAtencion());
            cs.setInt(2, modelo.getDiagnostico().getId());
            cs.setString(3, modelo.getObservaciones());
            cs.registerOutParameter(4, Types.INTEGER);
            cs.execute();
            modelo.setIdDiagnosticoAtencion(cs.getInt(4));
        }
    }

    @Override
    public void actualizar(DiagnosticoAtencion modelo) throws SQLException {
        String sql = "{call sp_diagnostico_atencion_modificar(?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdDiagnosticoAtencion());
            cs.setInt(2, modelo.getAtencion().getIdAtencion());
            cs.setInt(3, modelo.getDiagnostico().getId());
            cs.setString(4, modelo.getObservaciones());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_diagnostico_atencion_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
    }
}
