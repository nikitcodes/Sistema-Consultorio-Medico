package pe.edu.pucp.vizvall.bl.impl.atencion;

import pe.edu.pucp.vizvall.bl.atencion.DiagnosticoCie10BL;
import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.atencion.DiagnosticoCie10DAO;
import pe.edu.pucp.vizvall.dao.impl.atencion.DiagnosticoCie10DAOImpl;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.DiagnosticoCie10;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DiagnosticoCie10BLImpl implements DiagnosticoCie10BL {
    private final DiagnosticoCie10DAO diagnosticoDAO = new DiagnosticoCie10DAOImpl();
    private static final String RECURSO = "diagnostico CIE-10";
    private void validar(DiagnosticoCie10 d) {
        Validacion.obligatorio(d, RECURSO);
        Validacion.longitud(d.getCodigo(), "El código CIE-10", 1, 10);
        Validacion.longitud(d.getDescripcion(), "La descripción", 1, 250);
    }

    @Override
    public List<DiagnosticoCie10> listarTodos()   {
        try {
            return diagnosticoDAO.listar();
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public DiagnosticoCie10 obtenerPorId(int id)   {
        Validacion.id(id, RECURSO);
        try {
            DiagnosticoCie10 diagnostico = diagnosticoDAO.encontrarPorID(id);
            if (diagnostico == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return diagnostico;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void insertar(DiagnosticoCie10 diagnostico)   {
        validar(diagnostico);
        try {
            TransactionContext.begin();
            diagnosticoDAO.insertar(diagnostico);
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
    public void actualizar(DiagnosticoCie10 diagnostico)   {
        validar(diagnostico);
        Validacion.id(diagnostico.getId(), RECURSO);
        try {
            TransactionContext.begin();
            if (diagnosticoDAO.encontrarPorID(diagnostico.getId()) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, diagnostico.getId());
            }
            diagnosticoDAO.actualizar(diagnostico);
            TransactionContext.commit();
        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "actualizar", RECURSO);
        } catch (RuntimeException e) {
            TransactionContext.rollback();
            throw e;
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void eliminar(int id)   {
        Validacion.id(id, RECURSO);
        try {
            TransactionContext.begin();
            if (diagnosticoDAO.encontrarPorID(id) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            diagnosticoDAO.eliminar(id);
            TransactionContext.commit();
        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "eliminar", RECURSO);
        } catch (RuntimeException e) {
            TransactionContext.rollback();
            throw e;
        } finally {
            TransactionContext.close();
        }
    }
}