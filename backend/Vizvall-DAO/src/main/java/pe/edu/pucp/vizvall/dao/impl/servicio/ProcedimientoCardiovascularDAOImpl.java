package pe.edu.pucp.vizvall.dao.impl.servicio;

import pe.edu.pucp.vizvall.dao.impl.persona.MedicoEspecialistaDAOImpl;
import pe.edu.pucp.vizvall.dao.persona.MedicoEspecialistaDAO;
import pe.edu.pucp.vizvall.dao.servicio.ProcedimientoCardiovascularDAO;
import pe.edu.pucp.vizvall.dao.servicio.ServicioMedicoDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.TipoServicio;
import pe.edu.pucp.vizvall.model.persona.MedicoEspecialista;
import pe.edu.pucp.vizvall.model.servicio.ProcedimientoCardiovascular;

import java.sql.*;
import java.util.*;

public class ProcedimientoCardiovascularDAOImpl implements ProcedimientoCardiovascularDAO {

    private final ServicioMedicoDAO servicioMedicoDAO = new ServicioMedicoDAOImpl();
    private final MedicoEspecialistaDAO medicoEspecialistaDAO = new MedicoEspecialistaDAOImpl();

    private int llenar(ResultSet rs, ProcedimientoCardiovascular procedimiento) throws SQLException {
        procedimiento.setIdServicio(rs.getInt("id"));
        procedimiento.setTipoCuracion(rs.getString("tipo_curacion"));
        procedimiento.setCostoInsumosEspeciales(rs.getDouble("costo_insumos_especiales"));
        procedimiento.setHonorarioCirujano(rs.getDouble("honorario_cirujano"));
        return rs.getInt("cirujano_responsable_id");
    }

    @Override
    public List<ProcedimientoCardiovascular> listar() throws SQLException {
        String sql = "{call sp_procedimiento_cardiovascular_listar()}";
        Connection con = TransactionContext.getConnection();
        List<ProcedimientoCardiovascular> procedimientos = new ArrayList<>();
        Map<ProcedimientoCardiovascular, Integer> idCirujanoPorProc = new HashMap<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                ProcedimientoCardiovascular procedimiento = new ProcedimientoCardiovascular();
                idCirujanoPorProc.put(procedimiento, llenar(rs, procedimiento));
                procedimientos.add(procedimiento);
            }
        }
        Map<Integer, MedicoEspecialista> cache = new HashMap<>();
        for (ProcedimientoCardiovascular procedimiento : procedimientos) {
            int idCirujano = idCirujanoPorProc.get(procedimiento);
            if (!cache.containsKey(idCirujano)) {
                cache.put(idCirujano, medicoEspecialistaDAO.encontrarPorID(idCirujano,true));
            }
            procedimiento.setCirujanoResponsable(cache.get(idCirujano));
        }
        if (!procedimientos.isEmpty()) {
            servicioMedicoDAO.listarTodos(procedimientos);
        }
        return procedimientos;
    }

    @Override
    public ProcedimientoCardiovascular encontrarPorID(Integer id) throws SQLException {
        String sql = "{call sp_procedimiento_cardiovascular_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        ProcedimientoCardiovascular procedimiento = null;
        int idCirujano = 0;

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    procedimiento = new ProcedimientoCardiovascular();
                    idCirujano = llenar(rs, procedimiento);
                }
            }
        }
        if (procedimiento != null) {
            procedimiento.setCirujanoResponsable(medicoEspecialistaDAO.encontrarPorID(idCirujano,true));
            servicioMedicoDAO.listarUno(procedimiento);
        }
        return procedimiento;
    }

    @Override
    public void insertar(ProcedimientoCardiovascular modelo) throws SQLException {
        modelo.setTipoServicio(TipoServicio.PROCEDIMIENTO_CARDIOVASCULAR);
        servicioMedicoDAO.insertar(modelo);

        String sql = "{call sp_procedimiento_cardiovascular_insertar(?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdServicio());
            cs.setString(2, modelo.getTipoCuracion());
            cs.setDouble(3, modelo.getCostoInsumosEspeciales());
            cs.setDouble(4, modelo.getHonorarioCirujano());
            cs.setInt(5, modelo.getCirujanoResponsable().getId());
            cs.execute();
        }
    }

    @Override
    public void actualizar(ProcedimientoCardiovascular modelo) throws SQLException {
        modelo.setTipoServicio(TipoServicio.PROCEDIMIENTO_CARDIOVASCULAR);
        servicioMedicoDAO.actualizar(modelo);
        String sql = "{call sp_procedimiento_cardiovascular_modificar(?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdServicio());
            cs.setString(2, modelo.getTipoCuracion());
            cs.setDouble(3, modelo.getCostoInsumosEspeciales());
            cs.setDouble(4, modelo.getHonorarioCirujano());
            cs.setInt(5, modelo.getCirujanoResponsable().getId());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_procedimiento_cardiovascular_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
        servicioMedicoDAO.eliminar(id);
    }
}