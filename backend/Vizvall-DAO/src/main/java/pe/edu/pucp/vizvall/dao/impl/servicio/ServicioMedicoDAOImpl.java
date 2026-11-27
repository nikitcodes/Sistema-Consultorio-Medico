package pe.edu.pucp.vizvall.dao.impl.servicio;

import pe.edu.pucp.vizvall.dao.servicio.*;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.TipoServicio;
import pe.edu.pucp.vizvall.model.servicio.*;

import java.sql.*;
import java.util.*;

public class ServicioMedicoDAOImpl implements ServicioMedicoDAO {
    private void llenar(ResultSet rs, ServicioMedico servicio) throws SQLException {
        servicio.setIdServicio(rs.getInt("id"));
        servicio.setTipoServicio(TipoServicio.valueOf(rs.getString("tipo_servicio")));
        servicio.setCodigo(rs.getString("codigo"));
        servicio.setNombre(rs.getString("nombre"));
        servicio.setPrecioBase(rs.getDouble("precio_base"));
    }

    @Override
    public void listarTodos(Collection<? extends ServicioMedico> destinos) throws SQLException {
        Map<Integer, ServicioMedico> porID = new HashMap<>();
        for (ServicioMedico s : destinos) porID.put(s.getIdServicio(), s);

        String sql = "{call sp_servicio_medico_listar()}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                ServicioMedico servicio = porID.get(rs.getInt("id"));
                if (servicio != null) {
                    llenar(rs, servicio);
                }
            }
        }
    }

    @Override
    public void listarUno(ServicioMedico destino) throws SQLException {
        String sql = "{call sp_servicio_medico_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, destino.getIdServicio());
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    llenar(rs, destino);
                }
            }
        }
    }

    @Override
    public void insertar(ServicioMedico modelo) throws SQLException {
        String sql = "{call sp_servicio_medico_insertar(?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, modelo.getTipoServicio().name());
            cs.setString(2, modelo.getCodigo());
            cs.setString(3, modelo.getNombre());
            cs.setDouble(4, modelo.getPrecioBase());
            cs.registerOutParameter(5, Types.INTEGER);
            cs.execute();
            modelo.setIdServicio(cs.getInt(5));
        }
    }

    @Override
    public void actualizar(ServicioMedico modelo) throws SQLException {
        String sql = "{call sp_servicio_medico_modificar(?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdServicio());
            cs.setString(2, modelo.getTipoServicio().name());
            cs.setString(3, modelo.getCodigo());
            cs.setString(4, modelo.getNombre());
            cs.setDouble(5, modelo.getPrecioBase());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_servicio_medico_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
    }


}