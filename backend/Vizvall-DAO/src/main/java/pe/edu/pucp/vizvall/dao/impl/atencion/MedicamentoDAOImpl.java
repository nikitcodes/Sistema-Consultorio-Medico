package pe.edu.pucp.vizvall.dao.impl.atencion;

import pe.edu.pucp.vizvall.dao.atencion.MedicamentoDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.Medicamento;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicamentoDAOImpl implements MedicamentoDAO {

    public void llenar(ResultSet rs, Medicamento medicamento) throws SQLException {
        medicamento.setIdMedicamento(rs.getInt("id"));
        medicamento.setNombreMedicamento(rs.getString("nombre_medicamento"));
        medicamento.setPresentacion(rs.getString("presentacion"));
        medicamento.setConcentracion(rs.getString("concentracion"));
    }

    @Override
    public List<Medicamento> listar() throws SQLException {
        String sql = "{call sp_medicamento_listar()}";
        Connection con = TransactionContext.getConnection();
        List<Medicamento> medicamentos = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                Medicamento medicamento = new Medicamento(0, null, null, null);
                llenar(rs, medicamento);
                medicamentos.add(medicamento);
            }
        }
        return medicamentos;

    }

    @Override
    public Medicamento encontrarPorID(Integer id) throws SQLException {
        String sql = "{call sp_medicamento_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        Medicamento medicamento = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    medicamento = new Medicamento(0, null, null, null);
                    llenar(rs, medicamento);
                }
            }
        }
        return medicamento;

    }

    @Override
    public void insertar(Medicamento modelo) throws SQLException {
        String sql = "{call sp_medicamento_insertar(?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, modelo.getNombreMedicamento());
            cs.setString(2, modelo.getPresentacion());
            cs.setString(3, modelo.getConcentracion());
            cs.registerOutParameter(4, Types.INTEGER);
            cs.execute();
            modelo.setIdMedicamento(cs.getInt(4));
        }
    }

    @Override
    public void actualizar(Medicamento modelo) throws SQLException {
        String sql = "{call sp_medicamento_modificar(?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdMedicamento());
            cs.setString(2, modelo.getNombreMedicamento());
            cs.setString(3, modelo.getPresentacion());
            cs.setString(4, modelo.getConcentracion());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_medicamento_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
    }
}
