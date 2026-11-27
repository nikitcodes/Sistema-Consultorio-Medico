package pe.edu.pucp.vizvall.dao.impl.atencion;

import pe.edu.pucp.vizvall.dao.atencion.AtencionMedicaDAO;
import pe.edu.pucp.vizvall.dao.atencion.MedicamentoRecetadoDAO;
import pe.edu.pucp.vizvall.dao.atencion.RecetaDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.MedicamentoRecetado;
import pe.edu.pucp.vizvall.model.atencion.Receta;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RecetaDAOImpl implements RecetaDAO {
    private MedicamentoRecetadoDAO medicamentorecetadodao = new MedicamentoRecetadoDAOImpl();

    public void llenar(ResultSet rs, Receta receta,boolean esValido) throws SQLException {
        receta.setIdReceta(rs.getInt("id"));

        if(esValido) {
            AtencionMedicaDAO atencionmedicadao = new AtencionMedicaDAOImpl();

            receta.setAtencion(atencionmedicadao.encontrarPorID(rs.getInt("atencion_medica_id"), !esValido));
        }
        receta.setFechaEmision(rs.getObject("fecha_creacion", LocalDate.class));

        for (MedicamentoRecetado mr : medicamentorecetadodao.listarPorReceta(receta.getIdReceta())) {
            receta.agregarMedicamento(mr);
        }
    }

    @Override
    public List<Receta> listar(boolean esValido) throws SQLException {
        String sql = "{call sp_receta_listar()}";
        Connection con = TransactionContext.getConnection();
        List<Receta> recetas = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                Receta receta = new Receta();
                llenar(rs, receta,esValido);
                recetas.add(receta);
            }
        }
        return recetas;

    }

    @Override
    public Receta encontrarPorID(Integer id,boolean esValido) throws SQLException {
        String sql = "{call sp_receta_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        Receta receta = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    receta = new Receta();
                    llenar(rs, receta,esValido);
                }
            }
        }
        return receta;
    }

    @Override
    public List<Receta> listarPorAtencion(int id,boolean esValido) throws SQLException{
        String sql = "{call sp_receta_listar_por_atencion(?)}";
        Connection con = TransactionContext.getConnection();
        List<Receta> recetas = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1,id);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    Receta receta = new Receta();
                    llenar(rs, receta, esValido);
                    recetas.add(receta);
                }
            }
        }
        return recetas;
    }

    @Override
    public void insertar(Receta modelo) throws SQLException {
        String sql = "{call sp_receta_insertar(?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getAtencion().getIdAtencion());
            cs.setObject(2, modelo.getFechaEmision());
            cs.registerOutParameter(3, Types.INTEGER);
            cs.execute();
            modelo.setIdReceta(cs.getInt(3));
        }
        for (MedicamentoRecetado mr : modelo.getReceta()) {
            medicamentorecetadodao.insertar(modelo.getIdReceta(), mr);
        }
    }

    @Override
    public void actualizar(Receta modelo) throws SQLException {
        String sql = "{call sp_receta_modificar(?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdReceta());
            cs.setInt(2, modelo.getAtencion().getIdAtencion());
            cs.setObject(3, modelo.getFechaEmision());
            cs.execute();
        }
        medicamentorecetadodao.eliminarPorReceta(modelo.getIdReceta());
        for (MedicamentoRecetado mr : modelo.getReceta()) {
            medicamentorecetadodao.insertar(modelo.getIdReceta(), mr);
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_receta_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
    }
}
