package pe.edu.pucp.vizvall.dao.impl.persona;

import pe.edu.pucp.vizvall.dao.atencion.HorarioDisponibilidadDAO;
import pe.edu.pucp.vizvall.dao.impl.atencion.HorarioDisponibilidadDAOImpl;
import pe.edu.pucp.vizvall.dao.persona.EmpleadoDAO;
import pe.edu.pucp.vizvall.dao.persona.MedicoDAO;
import pe.edu.pucp.vizvall.dao.persona.MedicoEspecialistaDAO;
import pe.edu.pucp.vizvall.dao.persona.MedicoGeneralDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.HorarioDisponibilidad;
import pe.edu.pucp.vizvall.model.enums.EspecialidadMedica;
import pe.edu.pucp.vizvall.model.persona.Medico;
import pe.edu.pucp.vizvall.model.persona.MedicoEspecialista;
import pe.edu.pucp.vizvall.model.persona.MedicoGeneral;

import java.sql.*;
import java.util.*;

public class MedicoDAOImpl implements MedicoDAO {

    private final EmpleadoDAO empleadoDAO = new EmpleadoDAOImpl();


    public void llenar(ResultSet rs,Medico md,boolean esValido) throws SQLException {
        md.setCmp(rs.getString("cmp"));
        md.setEspecialidad(EspecialidadMedica.valueOf(rs.getString("especialidad")));

        List<HorarioDisponibilidad> horarios=new ArrayList<>();

        if(esValido){
            HorarioDisponibilidadDAO horarioDispo=new HorarioDisponibilidadDAOImpl();

            horarios= horarioDispo.listarPorIdMedico(md.getId(),!esValido);

        }
        md.setDisponibilidades(horarios);
    }


    @Override
    public void listarTodos(Collection<? extends Medico> destinos,boolean esValido) throws SQLException {
        Map<Integer, Medico> porID = new HashMap<>();
        for (Medico m : destinos) porID.put(m.getId(), m);

        String sql = "{call sp_medico_listar()}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                Medico medico = porID.get(rs.getInt("id"));
                if (medico != null) {
                    llenar(rs,medico,esValido);
                }
            }
        }
        empleadoDAO.llenarEmpleados(destinos);
    }

    @Override
    public void listarUno(Medico destino,boolean esValido) throws SQLException {
        String sql = "{call sp_medico_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, destino.getId());
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    destino.setCmp(rs.getString("cmp"));
                    destino.setEspecialidad(EspecialidadMedica.valueOf(rs.getString("especialidad")));
                }
            }
        }
        empleadoDAO.listarUno(destino);

    }

    @Override
    public void insertar(Medico modelo) throws SQLException {
        empleadoDAO.insertar(modelo);
        String sql = "{call sp_medico_insertar(?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getId());
            cs.setString(2, modelo.getCmp());
            cs.setString(3, modelo.getEspecialidades().name());
            cs.execute();
        }
    }

    @Override
    public void actualizar(Medico modelo) throws SQLException {
        empleadoDAO.actualizar(modelo);
        String sql = "{call sp_medico_modificar(?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getId());
            cs.setString(2, modelo.getCmp());
            cs.setString(3, modelo.getEspecialidades().name());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_medico_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
        empleadoDAO.eliminar(id);
    }


}