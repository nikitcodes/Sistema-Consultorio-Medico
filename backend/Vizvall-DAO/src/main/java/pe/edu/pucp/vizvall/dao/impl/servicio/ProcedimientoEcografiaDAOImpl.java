package pe.edu.pucp.vizvall.dao.impl.servicio;

import pe.edu.pucp.vizvall.dao.impl.persona.MedicoGeneralDAOImpl;
import pe.edu.pucp.vizvall.dao.persona.MedicoGeneralDAO;
import pe.edu.pucp.vizvall.dao.servicio.ProcedimientoEcografiaDAO;
import pe.edu.pucp.vizvall.dao.servicio.ServicioMedicoDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.TipoServicio;
import pe.edu.pucp.vizvall.model.persona.MedicoGeneral;
import pe.edu.pucp.vizvall.model.servicio.ProcedimientoEcografia;

import java.sql.*;
import java.util.*;

public class ProcedimientoEcografiaDAOImpl implements ProcedimientoEcografiaDAO {

    private final ServicioMedicoDAO servicioMedicoDAO = new ServicioMedicoDAOImpl();
    private final MedicoGeneralDAO medicoGeneralDAO = new MedicoGeneralDAOImpl();

    private int llenar(ResultSet rs, ProcedimientoEcografia ecografia) throws SQLException {
        ecografia.setIdServicio(rs.getInt("id"));
        ecografia.setRegionAnatomica(rs.getString("region_anatomica"));
        ecografia.setCostoInsumosEcografo(rs.getDouble("costo_insumos_ecografo"));
        ecografia.setBonificacionMedico(rs.getDouble("bonificacion_medico"));
        return rs.getInt("medico_operador_id");
    }

    @Override
    public List<ProcedimientoEcografia> listar() throws SQLException {
        String sql = "{call sp_procedimiento_ecografia_listar()}";
        Connection con = TransactionContext.getConnection();
        List<ProcedimientoEcografia> ecografias = new ArrayList<>();
        Map<ProcedimientoEcografia, Integer> idOperadorPorEco = new HashMap<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                ProcedimientoEcografia ecografia = new ProcedimientoEcografia();
                idOperadorPorEco.put(ecografia, llenar(rs, ecografia));
                ecografias.add(ecografia);
            }
        }
        Map<Integer, MedicoGeneral> cache = new HashMap<>();
        for (ProcedimientoEcografia ecografia : ecografias) {
            int idOperador = idOperadorPorEco.get(ecografia);
            if (!cache.containsKey(idOperador)) {
                cache.put(idOperador, medicoGeneralDAO.encontrarPorID(idOperador,true));
            }
            ecografia.setMedicoOperador(cache.get(idOperador));
        }
        if (!ecografias.isEmpty()) {
            servicioMedicoDAO.listarTodos(ecografias);
        }
        return ecografias;
    }

    @Override
    public ProcedimientoEcografia encontrarPorID(Integer id) throws SQLException {
        String sql = "{call sp_procedimiento_ecografia_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        ProcedimientoEcografia ecografia = null;
        int idOperador = 0;

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    ecografia = new ProcedimientoEcografia();
                    idOperador = llenar(rs, ecografia);
                }
            }
        }
        if (ecografia != null) {
            ecografia.setMedicoOperador(medicoGeneralDAO.encontrarPorID(idOperador,true));
            servicioMedicoDAO.listarUno(ecografia);
        }
        return ecografia;
    }

    @Override
    public void insertar(ProcedimientoEcografia modelo) throws SQLException {
        modelo.setTipoServicio(TipoServicio.ECOGRAFIA);
        servicioMedicoDAO.insertar(modelo);

        String sql = "{call sp_procedimiento_ecografia_insertar(?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdServicio());
            cs.setString(2, modelo.getRegionAnatomica());
            cs.setDouble(3, modelo.getCostoInsumosEcografo());
            cs.setDouble(4, modelo.getBonificacionMedico());
            cs.setInt(5, modelo.getMedicoOperador().getId());
            cs.execute();
        }
    }

    @Override
    public void actualizar(ProcedimientoEcografia modelo) throws SQLException {
        modelo.setTipoServicio(TipoServicio.ECOGRAFIA);
        servicioMedicoDAO.actualizar(modelo);

        String sql = "{call sp_procedimiento_ecografia_modificar(?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdServicio());
            cs.setString(2, modelo.getRegionAnatomica());
            cs.setDouble(3, modelo.getCostoInsumosEcografo());
            cs.setDouble(4, modelo.getBonificacionMedico());
            cs.setInt(5, modelo.getMedicoOperador().getId());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_procedimiento_ecografia_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
        servicioMedicoDAO.eliminar(id);
    }
}