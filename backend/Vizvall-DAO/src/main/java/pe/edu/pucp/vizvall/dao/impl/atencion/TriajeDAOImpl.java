package pe.edu.pucp.vizvall.dao.impl.atencion;

import pe.edu.pucp.vizvall.dao.atencion.TriajeDAO;
import pe.edu.pucp.vizvall.dao.impl.persona.PacienteDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.PersonalEnfermeriaDAOImpl;
import pe.edu.pucp.vizvall.dao.persona.PacienteDAO;
import pe.edu.pucp.vizvall.dao.persona.PersonalEnfermeriaDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.Triaje;
import pe.edu.pucp.vizvall.model.persona.PersonalEnfermeria;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TriajeDAOImpl implements TriajeDAO {

    private PersonalEnfermeriaDAO personalEnfermeriaDAO=new PersonalEnfermeriaDAOImpl();
    private PacienteDAO pacienteDAO=new PacienteDAOImpl();


    private void llenar(ResultSet rs, Triaje t) throws SQLException {
        t.setIdTriaje(rs.getInt("id"));
        t.setPesoKg(rs.getDouble("peso_kg"));
        t.setTallaMetros(rs.getDouble("talla_metros"));
        t.setPresionArterial(rs.getString("presion_arterial"));
        t.setTemperaturaCelsius(rs.getDouble("temperatura_celsius"));
        t.setFrecuenciaCardiacaLpm(rs.getInt("frecuencia_cardiaca_lpm"));
        t.setFechaHora(rs.getObject("fecha_hora", LocalDateTime.class));
        PersonalEnfermeria enfermero = new PersonalEnfermeria();
        enfermero.setId(rs.getInt("enfermero_id"));
        t.setEnfermeroResponsable(personalEnfermeriaDAO.encontrarPorID(enfermero.getId()));
        t.setPaciente(pacienteDAO.encontrarPorID(rs.getInt("paciente_id")));
    }

    private void setPresion(CallableStatement cs, int idx, String presion) throws SQLException {
        if (presion == null || presion.isBlank()) cs.setNull(idx, Types.VARCHAR);
        else cs.setString(idx, presion);
    }

    @Override
    public List<Triaje> listar() throws SQLException {
        String sql = "{call sp_triaje_listar()}";
        Connection con = TransactionContext.getConnection();
        List<Triaje> lista = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                Triaje t = new Triaje();
                llenar(rs, t);
                lista.add(t);
            }
        }
        return lista;

    }

    @Override
    public Triaje encontrarPorID(Integer id) throws SQLException {
        String sql = "{call sp_triaje_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        Triaje t = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    t = new Triaje();
                    llenar(rs, t);
                }
            }
        }
        return t;
    }

    @Override
    public void insertar(Triaje modelo) throws SQLException {
        String sql = "{call sp_triaje_insertar(?,?,?,?,?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setDouble(1, modelo.getPesoKg());
            cs.setDouble(2, modelo.getTallaMetros());
            setPresion(cs, 3, modelo.getPresionArterial());
            cs.setDouble(4, modelo.getTemperaturaCelsius());
            cs.setInt(5, modelo.getFrecuenciaCardiacaLpm());
            cs.setObject(6, modelo.getFechaHora() != null ? modelo.getFechaHora() : LocalDateTime.now());
            cs.setInt(7, modelo.getEnfermeroResponsable().getId());
            cs.setInt(8,modelo.getPaciente().getId());
            cs.registerOutParameter(9, Types.INTEGER);
            cs.execute();
            modelo.setIdTriaje(cs.getInt(9));
        }
    }

    @Override
    public void actualizar(Triaje modelo) throws SQLException {
        String sql = "{call sp_triaje_modificar(?,?,?,?,?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdTriaje());
            cs.setDouble(2, modelo.getPesoKg());
            cs.setDouble(3, modelo.getTallaMetros());
            setPresion(cs, 4, modelo.getPresionArterial());
            cs.setDouble(5, modelo.getTemperaturaCelsius());
            cs.setInt(6, modelo.getFrecuenciaCardiacaLpm());
            cs.setObject(7, modelo.getFechaHora() != null ? modelo.getFechaHora() : LocalDateTime.now());
            cs.setInt(8, modelo.getEnfermeroResponsable().getId());
            cs.setInt(9,modelo.getPaciente().getId());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_triaje_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
    }
}