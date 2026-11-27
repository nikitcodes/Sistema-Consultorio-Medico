package pe.edu.pucp.vizvall.dao.impl.atencion;

import pe.edu.pucp.vizvall.dao.atencion.*;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.AtencionMedica;
import pe.edu.pucp.vizvall.model.atencion.DiagnosticoAtencion;
import pe.edu.pucp.vizvall.model.atencion.DiagnosticoCie10;
import pe.edu.pucp.vizvall.model.atencion.Receta;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AtencionMedicaDAOImpl implements AtencionMedicaDAO {

    private CitaMedicaDAO citamedicadao = new CitaMedicaDAOImpl();
    private TriajeDAO triajedao = new TriajeDAOImpl();

    private void llenar(ResultSet rs, AtencionMedica atencion,boolean esValidoRec,boolean esValidoHcl) throws SQLException {
        atencion.setIdAtencion(rs.getInt("id"));
        atencion.setCitaAsociada(citamedicadao.encontrarPorID(rs.getInt("cita_asociada_id")));

        atencion.setTriaje(triajedao.encontrarPorID(rs.getInt("triaje_id")));

        if(esValidoHcl){
            HistoriaClinicaDAO historiaClinicaDAO = new HistoriaClinicaDAOImpl();
            atencion.setHistoriaClinica(historiaClinicaDAO.encontrarPorID(rs.getInt("historia_clinica_id"), !esValidoHcl));
        }

        atencion.setAnalisis(rs.getString("analisis"));
        atencion.setIndicaciones(rs.getString("indicaciones"));
        atencion.setFechaHora(rs.getObject("fecha_hora", LocalDateTime.class));
        atencion.setCompletada(rs.getBoolean("completada"));
        DiagnosticoAtencionDAO diagnosticoAtencionDAO = new DiagnosticoAtencionDAOImpl();
        List<DiagnosticoAtencion> listaDiag = diagnosticoAtencionDAO.listarPorAtencion(atencion.getIdAtencion());
        List<DiagnosticoCie10> diagCie10=new ArrayList<>();
        for (DiagnosticoAtencion da : listaDiag) {
            if (da.getDiagnostico() != null) {
                diagCie10.add(da.getDiagnostico());
            }
        }
        atencion.setDiagnosticos(diagCie10);
        List<Receta> recetas=new ArrayList<>();
        if(esValidoRec){
            RecetaDAO recetaDAO=new RecetaDAOImpl();

            recetas=recetaDAO.listarPorAtencion(atencion.getIdAtencion(),!esValidoRec);
        }
        atencion.setRecetas(recetas);

    }

    @Override
    public List<AtencionMedica> listar(boolean esValido) throws SQLException{
        String sql = "{call sp_atencion_medica_listar()}";
        Connection con = TransactionContext.getConnection();
        List<AtencionMedica> atenciones = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql);
             ResultSet rs = cs.executeQuery()) {
            while (rs.next()) {
                AtencionMedica atencion = new AtencionMedica();
                llenar(rs, atencion,esValido,true);
                atenciones.add(atencion);
            }
        }
        return atenciones;

    }

    @Override
    public AtencionMedica encontrarPorID(Integer id,boolean esValido) throws SQLException {
        String sql = "{call sp_atencion_medica_obtener_por_id(?)}";
        Connection con = TransactionContext.getConnection();
        AtencionMedica atencion = null;
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    atencion = new AtencionMedica();
                    llenar(rs, atencion,esValido,true);
                }
            }
        }
        return atencion;

    }

    @Override
    public void insertar(AtencionMedica modelo) throws SQLException {
        String sql = "{call sp_atencion_medica_insertar(?,?,?,?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getCitaAsociada().getIdCita());
            cs.setInt(2, modelo.getTriaje().getIdTriaje());

            cs.setInt(3, modelo.getHistoriaClinica().getIdHistoriaClinica());


            cs.setString(4, modelo.getAnalisis());
            cs.setString(5, modelo.getIndicaciones());
            cs.setObject(6, modelo.getFechaHora() != null ? modelo.getFechaHora() : LocalDateTime.now());
            cs.setBoolean(7, modelo.isCompletada());
            cs.registerOutParameter(8, Types.INTEGER);
            cs.execute();
            modelo.setIdAtencion(cs.getInt(8));
        }
        DiagnosticoAtencionDAO diagnosticoAtencionDAO = new DiagnosticoAtencionDAOImpl();
        if (modelo.getDiagnosticos() != null) {
            for (DiagnosticoCie10 d : modelo.getDiagnosticos()) {
                DiagnosticoAtencion da = new DiagnosticoAtencion(0, modelo, d, "Diagnóstico registrado");
                diagnosticoAtencionDAO.insertar(da);
            }
        }
    }

    @Override
    public void actualizar(AtencionMedica modelo) throws SQLException {
        String sql = "{call sp_atencion_medica_modificar(?,?,?,?,?,?,?,?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, modelo.getIdAtencion());
            cs.setInt(2, modelo.getCitaAsociada().getIdCita());
            cs.setInt(3, modelo.getTriaje().getIdTriaje());


            cs.setInt(4, modelo.getHistoriaClinica().getIdHistoriaClinica());

            cs.setString(5, modelo.getAnalisis());
            cs.setString(6, modelo.getIndicaciones());
            cs.setObject(7, modelo.getFechaHora() != null ? modelo.getFechaHora() : LocalDateTime.now());
            cs.setBoolean(8, modelo.isCompletada());
            cs.execute();
        }
    }

    @Override
    public void eliminar(Integer id) throws SQLException {
        String sql = "{call sp_atencion_medica_eliminar(?)}";
        Connection con = TransactionContext.getConnection();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, id);
            cs.execute();
        }
    }

    @Override
    public List<AtencionMedica> listarPorIdHistoria(int id,boolean esValido) throws SQLException{
        String sql = "{call sp_atencion_medica_listar_por_historia(?)}";
        Connection con = TransactionContext.getConnection();
        List<AtencionMedica> atenciones = new ArrayList<>();
        try (CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1,id);
            try(ResultSet rs = cs.executeQuery()){
                while (rs.next()) {
                    AtencionMedica atencion = new AtencionMedica();
                    llenar(rs, atencion, true,esValido);
                    atenciones.add(atencion);
                }
            }
        }
        return atenciones;
    }
}
