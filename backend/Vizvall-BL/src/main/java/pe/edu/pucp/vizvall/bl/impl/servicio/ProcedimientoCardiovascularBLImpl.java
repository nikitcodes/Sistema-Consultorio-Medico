package pe.edu.pucp.vizvall.bl.impl.servicio;

import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.servicio.ProcedimientoCardiovascularBL;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.impl.servicio.ProcedimientoCardiovascularDAOImpl;
import pe.edu.pucp.vizvall.dao.servicio.ProcedimientoCardiovascularDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.servicio.ExamenLaboratorio;
import pe.edu.pucp.vizvall.model.servicio.ProcedimientoCardiovascular;
import pe.edu.pucp.vizvall.model.servicio.ServicioMedico;

import java.sql.SQLException;
import java.util.List;

public class ProcedimientoCardiovascularBLImpl implements ProcedimientoCardiovascularBL {

    private final ProcedimientoCardiovascularDAO procedimientoDAO = new ProcedimientoCardiovascularDAOImpl();
    private static final String RECURSO = "procedimiento cardiovascular";
    private static final String SUJETO = "El procedimiento cardiovascular";
    @Override
    public List<ProcedimientoCardiovascular> listarTodos() {
        try {
            return procedimientoDAO.listar();
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public ProcedimientoCardiovascular obtenerPorId(int id) {
        Validacion.id(id, SUJETO);
        try {
            ProcedimientoCardiovascular procedimientoCardiovascular = procedimientoDAO.encontrarPorID(id);
            if (procedimientoCardiovascular == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return procedimientoCardiovascular;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void insertar(ProcedimientoCardiovascular procedimiento) {
        validar(procedimiento);
        try {
            TransactionContext.begin();
            procedimientoDAO.insertar(procedimiento);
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
    public void actualizar(ProcedimientoCardiovascular procedimiento) {
        validar(procedimiento);
        Validacion.id(procedimiento.getIdServicio(), SUJETO);
        try {
            TransactionContext.begin();
            if (procedimientoDAO.encontrarPorID(procedimiento.getIdServicio()) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, procedimiento.getIdServicio());
            }
            procedimientoDAO.actualizar(procedimiento);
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
    public void eliminar(int id) {
        Validacion.id(id, SUJETO);
        try {
            TransactionContext.begin();
            if (procedimientoDAO.encontrarPorID(id) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            procedimientoDAO.eliminar(id);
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

    private void validar(ProcedimientoCardiovascular servicio) {
        Validacion.obligatorio(servicio, SUJETO);
        Validacion.id(servicio.getCirujanoResponsable().getId(), "El cirujano responsable");
        Validacion.textoObligatorio(servicio.getCodigo(), "El código del servicio");
        Validacion.obligatorio(servicio.getCirujanoResponsable(), "El cirujano responsable");
        Validacion.textoObligatorio(servicio.getNombre(), "El nombre del servicio");
        Validacion.noNegativo(servicio.getPrecioBase(), "El precio base");
        Validacion.textoObligatorio(servicio.getTipoCuracion(), "El tipo de curación");
        Validacion.noNegativo(servicio.getCostoInsumosEspeciales(), "El costo de insumos especiales");
        Validacion.noNegativo(servicio.getHonorarioCirujano(), "El honorario del cirujano");
    }
}