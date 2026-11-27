package pe.edu.pucp.vizvall.bl.impl.servicio;

import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.servicio.ProcedimientoEcografiaBL;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.impl.servicio.ProcedimientoEcografiaDAOImpl;
import pe.edu.pucp.vizvall.dao.servicio.ProcedimientoEcografiaDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.servicio.ProcedimientoCardiovascular;
import pe.edu.pucp.vizvall.model.servicio.ProcedimientoEcografia;
import pe.edu.pucp.vizvall.model.servicio.ServicioMedico;

import java.sql.SQLException;
import java.util.List;

public class ProcedimientoEcografiaBLImpl implements ProcedimientoEcografiaBL {

    private final ProcedimientoEcografiaDAO ecografiaDAO = new ProcedimientoEcografiaDAOImpl();
    private static final String RECURSO = "procedimiento ecografia";
    private static final String SUJETO = "El procedimiento de ecografia";
    @Override
    public List<ProcedimientoEcografia> listarTodos() {
        try {
            return ecografiaDAO.listar();
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public ProcedimientoEcografia obtenerPorId(int id) {
        Validacion.id(id, SUJETO);
        try {
            ProcedimientoEcografia procedimientoEcografia = ecografiaDAO.encontrarPorID(id);
            if (procedimientoEcografia == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return procedimientoEcografia;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void insertar(ProcedimientoEcografia ecografia) {
        validar(ecografia);
        try {
            TransactionContext.begin();
            ecografiaDAO.insertar(ecografia);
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
    public void actualizar(ProcedimientoEcografia ecografia) {
        validar(ecografia);
        Validacion.id(ecografia.getIdServicio(), SUJETO);
        try {
            TransactionContext.begin();
            if (ecografiaDAO.encontrarPorID(ecografia.getIdServicio()) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, ecografia.getIdServicio());
            }
            ecografiaDAO.actualizar(ecografia);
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
            if (ecografiaDAO.encontrarPorID(id) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            ecografiaDAO.eliminar(id);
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


    private void validar(ProcedimientoEcografia ecografia) {
        Validacion.obligatorio(ecografia, SUJETO);
        Validacion.textoObligatorio(ecografia.getCodigo(), "El código del servicio");
        Validacion.textoObligatorio(ecografia.getNombre(), "El nombre del servicio");
        Validacion.noNegativo(ecografia.getPrecioBase(), "El precio base");
        Validacion.textoObligatorio(ecografia.getRegionAnatomica(), "La región anatómica");
        Validacion.noNegativo(ecografia.getCostoInsumosEcografo(), "El costo de insumos del ecógrafo");
        Validacion.noNegativo(ecografia.getBonificacionMedico(), "La bonificación del médico");
        Validacion.obligatorio(ecografia.getMedicoOperador(), "El médico operador");
        Validacion.id(ecografia.getMedicoOperador().getId(), "El médico operador");
    }
}