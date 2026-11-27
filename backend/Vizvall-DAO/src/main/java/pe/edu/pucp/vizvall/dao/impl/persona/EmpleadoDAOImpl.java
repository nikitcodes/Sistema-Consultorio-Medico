package pe.edu.pucp.vizvall.dao.impl.persona;

import pe.edu.pucp.vizvall.dao.persona.*;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.persona.*;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class EmpleadoDAOImpl implements EmpleadoDAO {

    private final PersonaDAO personaDAO = new PersonaDAOImpl();

    @Override
    public void llenarEmpleados(Collection<? extends Empleado> destinos) throws SQLException {
        Map<Integer, Empleado> porID = new HashMap<>();
        for (Empleado e : destinos) porID.put(e.getId(), e);

        String sql = "{call sp_empleado_listar()}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                Empleado empleado = porID.get(rs.getInt("id"));
                if (empleado != null) {
                    empleado.setCodigoEmpleado(rs.getString("codigo_empleado"));
                    empleado.setSueldoBase(rs.getDouble("sueldo_base"));
                    empleado.setFechaIngreso(rs.getObject("fecha_ingreso", LocalDate.class));
                }
            }
        }
        personaDAO.llenarPersona(destinos);
    }

    @Override
    public boolean existePorCodigoEmpleado(String codigoEmpleado, int excluirId) throws SQLException {
        String sql = "{call sp_empleado_existe_por_codigo(?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setString(1, codigoEmpleado);
            cs.setInt(2, excluirId);
            try (ResultSet rs = cs.executeQuery()) {
                return rs.next() && rs.getBoolean("existe");
            }
        }
    }

    @Override
    public void listarUno(Empleado destino) throws SQLException {
        String sql = "{call sp_empleado_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, destino.getId());
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    destino.setCodigoEmpleado(rs.getString("codigo_empleado"));
                    destino.setSueldoBase(rs.getDouble("sueldo_base"));
                    destino.setFechaIngreso(rs.getObject("fecha_ingreso", LocalDate.class));
                }
            }
        }
        personaDAO.cargar(destino.getId(), destino);
    }

    @Override
    public void insertar(Empleado modelo) throws SQLException {
        personaDAO.insertar(modelo);

        String sql = "{call sp_empleado_insertar(?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getId());
            cs.setString(2, modelo.getCodigoEmpleado());
            cs.setDouble(3, modelo.getSueldoBase());
            cs.setObject(4, modelo.getFechaIngreso());
            cs.execute();
        }
    }

    @Override
    public void actualizar(Empleado modelo) throws SQLException {
        personaDAO.actualizar(modelo);
        String sql = "{call sp_empleado_modificar(?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getId());
            cs.setString(2, modelo.getCodigoEmpleado());
            cs.setDouble(3, modelo.getSueldoBase());
            cs.setObject(4, modelo.getFechaIngreso());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_empleado_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
        personaDAO.eliminar(id);
    }




}