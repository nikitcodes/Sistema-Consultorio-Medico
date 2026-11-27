package pe.edu.pucp.vizvall.dao.impl.atencion;

import pe.edu.pucp.vizvall.dao.atencion.AtencionMedicaDAO;
import pe.edu.pucp.vizvall.dao.atencion.HistoriaClinicaDAO;
import pe.edu.pucp.vizvall.dao.impl.persona.PacienteDAOImpl;
import pe.edu.pucp.vizvall.dao.persona.PacienteDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.AtencionMedica;
import pe.edu.pucp.vizvall.model.atencion.HistoriaClinica;
import pe.edu.pucp.vizvall.model.enums.AntecedenteMedico;
import pe.edu.pucp.vizvall.model.persona.Paciente;

import java.lang.reflect.AnnotatedType;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;


public class HistoriaClinicaDAOImpl implements HistoriaClinicaDAO {

    private PacienteDAO pacienteDao =new PacienteDAOImpl();


    private void llenar(ResultSet rs, HistoriaClinica hc,boolean esValido) throws SQLException {
        hc.setIdHistoriaClinica(rs.getInt("id"));
        Paciente paciente = new Paciente();
        paciente = pacienteDao.encontrarPorID(rs.getInt("paciente_id"));
        hc.setPaciente(paciente);
        Timestamp ts = rs.getTimestamp("fecha_apertura");
        if (ts != null) hc.setFechaApertura(ts.toLocalDateTime().toLocalDate());
        hc.setAntecedente(AntecedenteMedico.valueOf(rs.getString("antecedente_medico")));
        List<AtencionMedica> atenciones=new ArrayList<>();
        if(esValido){
            AtencionMedicaDAO atencionMedicaDAO=new AtencionMedicaDAOImpl();
            atenciones=atencionMedicaDAO.listarPorIdHistoria(hc.getIdHistoriaClinica(),!esValido);
        }
        hc.setAtenciones(atenciones);

    }

    @Override
    public List<HistoriaClinica> listar(boolean esValido) throws SQLException {
        String sql = "{call sp_historia_clinica_listar()}";
        Connection con = TransactionContext.getConnection();
        List<HistoriaClinica> lista = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                HistoriaClinica hc = new HistoriaClinica();
                llenar(rs, hc,esValido);
                lista.add(hc);
            }
        }
        return lista;
    }

    @Override
    public HistoriaClinica encontrarPorID(Integer id,boolean esValido) throws SQLException {
        String sql = "{call sp_historia_clinica_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        HistoriaClinica hc = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    hc = new HistoriaClinica();
                    llenar(rs, hc,esValido);
                }
            }
        }
        return hc;
    }

    @Override
    public void insertar(HistoriaClinica modelo) throws SQLException {
        String sql = "{call sp_historia_clinica_insertar(?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getPaciente().getId());
            cs.setObject(2, modelo.getFechaApertura());
            cs.setString(3, modelo.getAntecedente().name());
            cs.registerOutParameter(4, Types.INTEGER);
            cs.execute();
            modelo.setIdHistoriaClinica(cs.getInt(4));
        }

    }

    @Override
    public void actualizar(HistoriaClinica modelo) throws SQLException {
        String sql = "{call sp_historia_clinica_modificar(?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdHistoriaClinica());
            cs.setInt(2, modelo.getPaciente().getId());
            SimpleDateFormat sdf=new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
            cs.setObject(3, modelo.getFechaApertura());
            cs.setString(4, modelo.getAntecedente().name());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_historia_clinica_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
    }


    @Override
    public HistoriaClinica encontrarPorPaciente(int idPaciente, boolean esValido) throws SQLException {
        String sql = "{call sp_historia_clinica_obtener_por_paciente(?)}";
        Connection con = TransactionContext.getConnection();
        HistoriaClinica hc = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idPaciente);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    hc = new HistoriaClinica();
                    llenar(rs, hc, esValido);   // esValido = true carga también las atenciones
                }
            }
        }
        return hc;
    }
}