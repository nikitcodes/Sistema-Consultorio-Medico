package pe.edu.pucp.vizvall.dao.impl.atencion;

import pe.edu.pucp.vizvall.dao.atencion.MedicamentoDAO;
import pe.edu.pucp.vizvall.dao.atencion.MedicamentoRecetadoDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.Medicamento;
import pe.edu.pucp.vizvall.model.atencion.MedicamentoRecetado;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicamentoRecetadoDAOImpl implements MedicamentoRecetadoDAO {
    private MedicamentoDAO medicamentodao = new MedicamentoDAOImpl();

    public void llenar(ResultSet rs, MedicamentoRecetado medicamentoRecetado) throws SQLException {
        Medicamento medicamento = medicamentodao.encontrarPorID(rs.getInt("id_medicamento"));
        medicamentoRecetado.setMedicamento(medicamento);
        medicamentoRecetado.setDosis(rs.getString("dosis"));
        medicamentoRecetado.setDuracionTratamiento(rs.getString("duracion_tratamiento"));
    }

    @Override
    public List<MedicamentoRecetado> listarPorReceta(int idReceta) throws SQLException {
        String sql = "{call sp_medicamento_recetado_listar_por_receta(?)}";
        Connection con = TransactionContext.getConnection();
        List<MedicamentoRecetado> medicamentos = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idReceta);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    MedicamentoRecetado mr = new MedicamentoRecetado(null, null, null);
                    llenar(rs, mr);
                    medicamentos.add(mr);
                }
            }
        }
        return medicamentos;
    }

    @Override
    public void insertar(int idReceta, MedicamentoRecetado modelo) throws SQLException {
        String sql = "{call sp_medicamento_recetado_insertar(?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getMedicamento().getIdMedicamento());
            cs.setInt(2, idReceta);
            cs.setString(3, modelo.getDosis());
            cs.setString(4, modelo.getDuracionTratamiento());
            cs.execute();
        }
    }

    @Override
    public void actualizar(int idReceta, MedicamentoRecetado modelo) throws SQLException {
        String sql = "{call sp_medicamento_recetado_modificar(?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getMedicamento().getIdMedicamento());
            cs.setInt(2, idReceta);
            cs.setString(3, modelo.getDosis());
            cs.setString(4, modelo.getDuracionTratamiento());
            cs.execute();
        }
    }

    @Override
    public void eliminar(int idReceta, int idMedicamento) throws SQLException {
        String sql = "{call sp_medicamento_recetado_eliminar(?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idMedicamento);
            cs.setInt(2, idReceta);
            cs.execute();
        }
    }

    @Override
    public void eliminarPorReceta(int idReceta) throws SQLException {
        String sql = "{call sp_medicamento_recetado_eliminar_por_receta(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idReceta);
            cs.execute();
        }
    }

    @Override
    public MedicamentoRecetado obtenerPorId(int idMedicamento, int idReceta) throws SQLException {
        String sql="{call sp_medicamento_recetado_obtener_por_id(?,?)}";
        Connection con = TransactionContext.getConnection();
        MedicamentoRecetado mr = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idMedicamento);
            cs.setInt(2, idReceta);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    mr = new MedicamentoRecetado(null, null, null);
                    llenar(rs, mr);
                }
            }
        }
        return mr;
    }
}
