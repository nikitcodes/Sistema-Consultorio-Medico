package pe.edu.pucp.vizvall.dao.impl.servicio;

import pe.edu.pucp.vizvall.dao.impl.laboratorio.LaboratorioExternoDAOImpl;
import pe.edu.pucp.vizvall.dao.laboratorio.LaboratorioExternoDAO;
import pe.edu.pucp.vizvall.dao.servicio.ExamenLaboratorioDAO;
import pe.edu.pucp.vizvall.dao.servicio.ServicioMedicoDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.TipoServicio;
import pe.edu.pucp.vizvall.model.laboratorio.LaboratorioExterno;
import pe.edu.pucp.vizvall.model.servicio.ExamenLaboratorio;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExamenLaboratorioDAOImpl implements ExamenLaboratorioDAO {

    private final ServicioMedicoDAO servicioMedicoDAO = new ServicioMedicoDAOImpl();

    private final LaboratorioExternoDAO laboratorioDAO = new LaboratorioExternoDAOImpl();


    private int llenar(ResultSet rs, ExamenLaboratorio examen) throws SQLException {
        examen.setIdServicio(rs.getInt("id"));
        examen.setIndicacionesPreparacion(rs.getString("indicaciones_preparacion"));
        return rs.getInt("laboratorio_convenio_id");

    }

    @Override
    public List<ExamenLaboratorio> listar() throws SQLException {
        String sql = "{call sp_examen_laboratorio_listar()}";
        Connection con = TransactionContext.getConnection();
        List<ExamenLaboratorio> examenes = new ArrayList<>();
        Map<ExamenLaboratorio, Integer> idLabPorExamen = new HashMap<>();

        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                ExamenLaboratorio examen = new ExamenLaboratorio();
                idLabPorExamen.put(examen, llenar(rs, examen));
                examenes.add(examen);
            }
        }

        Map<Integer, LaboratorioExterno> cache = new HashMap<>();
        for (ExamenLaboratorio examen : examenes) {
            int idLab = idLabPorExamen.get(examen);
            if (!cache.containsKey(idLab)) {
                cache.put(idLab, laboratorioDAO.encontrarPorID(idLab));
            }
            examen.setLaboratorioConvenio(cache.get(idLab));
        }

        if (!examenes.isEmpty()) {
            servicioMedicoDAO.listarTodos(examenes);
        }
        return examenes;

    }

    @Override
    public ExamenLaboratorio encontrarPorID(Integer id) throws SQLException {
        String sql = "{call sp_examen_laboratorio_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        ExamenLaboratorio examen = null;
        int idLab = 0;

        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    examen = new ExamenLaboratorio();
                    idLab = llenar(rs, examen);
                }
            }
        }
        if (examen != null) {
            examen.setLaboratorioConvenio(laboratorioDAO.encontrarPorID(idLab));
            servicioMedicoDAO.listarUno(examen);
        }
        return examen;

    }

    @Override
    public void insertar(ExamenLaboratorio modelo) throws SQLException {
        modelo.setTipoServicio(TipoServicio.EXAMEN_LABORATORIO);
        servicioMedicoDAO.insertar(modelo);
        String sql = "{call sp_examen_laboratorio_insertar(?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdServicio());
            cs.setString(2, modelo.getIndicacionesPreparacion());
            cs.setInt(3, modelo.getLaboratorioConvenio().getID());
            cs.execute();
        }
    }

    @Override
    public void actualizar(ExamenLaboratorio modelo) throws SQLException {
        modelo.setTipoServicio(TipoServicio.EXAMEN_LABORATORIO);
        servicioMedicoDAO.actualizar(modelo);

        String sql = "{call sp_examen_laboratorio_modificar(?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdServicio());
            cs.setString(2, modelo.getIndicacionesPreparacion());
            cs.setInt(3, modelo.getLaboratorioConvenio().getID());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_examen_laboratorio_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
        servicioMedicoDAO.eliminar(id);
    }
}