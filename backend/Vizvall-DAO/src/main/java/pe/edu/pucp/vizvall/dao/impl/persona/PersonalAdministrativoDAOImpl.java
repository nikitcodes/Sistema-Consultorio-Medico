package pe.edu.pucp.vizvall.dao.impl.persona;


import pe.edu.pucp.vizvall.dao.persona.PersonalAdministrativoDAO;
import pe.edu.pucp.vizvall.dao.persona.EmpleadoDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.CargoAdministrativo;
import pe.edu.pucp.vizvall.model.persona.PersonalAdministrativo;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PersonalAdministrativoDAOImpl implements PersonalAdministrativoDAO {

    private EmpleadoDAOImpl empleadoDAO = new EmpleadoDAOImpl();

    public void llenar(ResultSet rs, PersonalAdministrativo personal) throws SQLException {

        personal.setId(rs.getInt("id"));
        personal.setCargo(CargoAdministrativo.valueOf(rs.getString("cargo")));
        personal.setBonificacionGestion(rs.getDouble("bonificacion_gestion"));


    }


    @Override
    public List<PersonalAdministrativo> listar() throws SQLException {
        String sql = "{call sp_personal_administrativo_listar()}";

        Connection con = TransactionContext.getConnection();
        List<PersonalAdministrativo> personal = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                PersonalAdministrativo administrativo = new PersonalAdministrativo();
                llenar(rs, administrativo);
                personal.add(administrativo);
            }
        }
        if(!personal.isEmpty()) {
            empleadoDAO.llenarEmpleados(personal);
        }
        return personal;
    }

    @Override
    public PersonalAdministrativo encontrarPorID(Integer id) throws SQLException {
        String sql = "{call sp_personal_administrativo_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        PersonalAdministrativo personal = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    personal = new PersonalAdministrativo();
                    llenar(rs, personal);
                }
            }
        }
        if (personal != null) {
            empleadoDAO.listarUno(personal);
        }
        return personal;
    }

    @Override
    public void insertar(PersonalAdministrativo personalAdministrativo) throws SQLException {
        String sql = "{call sp_personal_administrativo_insertar(?,?,?)}";
        empleadoDAO.insertar(personalAdministrativo);
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, personalAdministrativo.getId());
            cs.setString(2, personalAdministrativo.getCargo().name());
            cs.setDouble(3, personalAdministrativo.getBonificacionGestion());
            cs.execute();
        }
    }

    @Override
    public void actualizar(PersonalAdministrativo personalAdministrativo) throws SQLException {
        String sql = "{call sp_personal_administrativo_modificar(?,?,?)}";
        empleadoDAO.actualizar(personalAdministrativo);
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, personalAdministrativo.getId());
            cs.setString(2, personalAdministrativo.getCargo().name());
            cs.setDouble(3, personalAdministrativo.getBonificacionGestion());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_personal_administrativo_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
        empleadoDAO.eliminar(id);

    }
}