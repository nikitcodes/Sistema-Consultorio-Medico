package pe.edu.pucp.vizvall.bl.impl.atencion;

import pe.edu.pucp.vizvall.bl.atencion.DiagnosticoAtencionBL;
import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.atencion.DiagnosticoAtencionDAO;
import pe.edu.pucp.vizvall.dao.impl.atencion.DiagnosticoAtencionDAOImpl;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.AtencionMedica;
import pe.edu.pucp.vizvall.model.atencion.DiagnosticoAtencion;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DiagnosticoAtencionBLImpl implements DiagnosticoAtencionBL {
    private final DiagnosticoAtencionDAO diagnosticoDAO = new DiagnosticoAtencionDAOImpl();
    private static final String RECURSO = "diagnostico atencion";
    @Override
    public List<DiagnosticoAtencion> listarTodos() {
        try {
            return diagnosticoDAO.listar();
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public List<DiagnosticoAtencion> listarPorAtencion(int idAtencion) {
        Validacion.id(idAtencion, "La atención médica");
        try {
            return diagnosticoDAO.listarPorAtencion(idAtencion);
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public DiagnosticoAtencion obtenerPorId(int id) {
        Validacion.id(id, RECURSO);
        try {
            DiagnosticoAtencion diagnosticoAtencion =diagnosticoDAO.encontrarPorID(id);
            if(diagnosticoAtencion==null){
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return diagnosticoAtencion;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void insertar(DiagnosticoAtencion da) {
        validar(da);
        try {
            TransactionContext.begin();
            diagnosticoDAO.insertar(da);
            TransactionContext.commit();
        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "insertar", RECURSO);
        } catch (RuntimeException e) {
            TransactionContext.rollback();
            throw e;
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void actualizar(DiagnosticoAtencion da) {
        validar(da);
        Validacion.id(da.getIdDiagnosticoAtencion(),RECURSO);
        try {
            TransactionContext.begin();
            if (diagnosticoDAO.encontrarPorID(da.getIdDiagnosticoAtencion()) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, da.getIdDiagnosticoAtencion());
            }
            diagnosticoDAO.actualizar(da);
            TransactionContext.commit();
        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "actualizar", RECURSO);
        }catch (RuntimeException e) {
            TransactionContext.rollback();
            throw e;

        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void eliminar(int id) {
        Validacion.id(id, RECURSO);
        try {
            TransactionContext.begin();
            if(diagnosticoDAO.encontrarPorID(id)==null){
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            diagnosticoDAO.eliminar(id);
            TransactionContext.commit();
        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "eliminar", RECURSO);
        } catch (RuntimeException e){
            TransactionContext.rollback();
            throw e;
        }finally {
            TransactionContext.close();
        }
    }

    private void validar(DiagnosticoAtencion da) {
        Validacion.obligatorio(da, "El diagnóstico de atención");
        Validacion.obligatorio(da.getAtencion(), "La atención médica asociada");
        Validacion.id(da.getAtencion().getIdAtencion(), "La atención médica asociada");
        Validacion.obligatorio(da.getDiagnostico(), "El diagnóstico CIE-10");
        Validacion.id(da.getDiagnostico().getId(), "El diagnóstico CIE-10");
    }
}