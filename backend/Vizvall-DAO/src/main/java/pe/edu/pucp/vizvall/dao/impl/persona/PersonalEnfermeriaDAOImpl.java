package pe.edu.pucp.vizvall.dao.impl.persona;

import pe.edu.pucp.vizvall.dao.persona.EmpleadoDAO;
import pe.edu.pucp.vizvall.dao.persona.PersonalEnfermeriaDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.TipoPersona;
import pe.edu.pucp.vizvall.model.persona.PersonalEnfermeria;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonalEnfermeriaDAOImpl implements PersonalEnfermeriaDAO {

    private EmpleadoDAOImpl empleadoDAO = new EmpleadoDAOImpl();

    private void llenar(ResultSet rs, PersonalEnfermeria enfermera) throws SQLException {
        enfermera.setId(rs.getInt("id"));
        enfermera.setColegiaturaCEP(rs.getString("colegiatura_cep"));
        enfermera.setTurnoAsignado(rs.getString("turno_asignado"));
    }

    @Override
    public List<PersonalEnfermeria> listar() throws SQLException {
        String sql = "{call sp_personal_enfermeria_listar()}";
        Connection con = TransactionContext.getConnection();
        List<PersonalEnfermeria> enfermeras = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                PersonalEnfermeria enfermera = new PersonalEnfermeria();
                llenar(rs, enfermera);
                enfermeras.add(enfermera);
            }
        }
        if (!enfermeras.isEmpty()) {


            empleadoDAO.llenarEmpleados(enfermeras);
        }
        return enfermeras;
    }

    @Override
    public PersonalEnfermeria encontrarPorID(Integer id) throws SQLException {
        String sql = "{call sp_personal_enfermeria_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        PersonalEnfermeria enfermera = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    enfermera = new PersonalEnfermeria();
                    llenar(rs, enfermera);
                }
            }
        }
        if (enfermera != null) {
            empleadoDAO.listarUno(enfermera);
        }
        return enfermera;
    }

    @Override
    public void insertar(PersonalEnfermeria modelo) throws SQLException {
        modelo.setTipoPersona(TipoPersona.PERSONAL_ENFERMERIA);
        empleadoDAO.insertar(modelo);

        String sql = "{call sp_personal_enfermeria_insertar(?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getId());
            cs.setString(2, modelo.getColegiaturaCEP());
            cs.setString(3, modelo.getTurnoAsignado());
            cs.execute();
        }
    }

    @Override
    public void actualizar(PersonalEnfermeria modelo) throws SQLException {
        modelo.setTipoPersona(TipoPersona.PERSONAL_ENFERMERIA);
        empleadoDAO.actualizar(modelo);

        String sql = "{call sp_personal_enfermeria_modificar(?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getId());
            cs.setString(2, modelo.getColegiaturaCEP());
            cs.setString(3, modelo.getTurnoAsignado());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_personal_enfermeria_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
        empleadoDAO.eliminar(id);
    }
}