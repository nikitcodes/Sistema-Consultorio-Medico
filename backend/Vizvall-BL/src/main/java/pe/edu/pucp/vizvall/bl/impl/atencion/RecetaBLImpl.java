package pe.edu.pucp.vizvall.bl.impl.atencion;

import pe.edu.pucp.vizvall.bl.atencion.RecetaBL;
import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.atencion.MedicamentoDAO;
import pe.edu.pucp.vizvall.dao.atencion.RecetaDAO;
import pe.edu.pucp.vizvall.dao.impl.atencion.MedicamentoDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.atencion.RecetaDAOImpl;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.Medicamento;
import pe.edu.pucp.vizvall.model.atencion.MedicamentoRecetado;
import pe.edu.pucp.vizvall.model.atencion.Receta;

import java.sql.SQLException;
import java.util.List;

public class RecetaBLImpl implements RecetaBL {
    private RecetaDAO recetaDAO = new RecetaDAOImpl();
    private static final String RECURSO = "receta";

    @Override
    public List<Receta> listarTodos() {

        try {
            return recetaDAO.listar(true);
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public Receta obtenerPorId(int id) {
        Validacion.id(id, RECURSO);
        try {
            Receta receta=recetaDAO.encontrarPorID(id,true);
            if (receta == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return receta;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void insertar(Receta receta) {
        validar(receta);
        try {
            TransactionContext.begin();
            recetaDAO.insertar(receta);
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
    public void actualizar(Receta receta) {
        validar(receta);
        Validacion.id(receta.getIdReceta(), RECURSO);
        try {
            TransactionContext.begin();
            if (recetaDAO.encontrarPorID(receta.getIdReceta(),true) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, receta.getIdReceta());
            }
            recetaDAO.actualizar(receta);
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
        Validacion.id(id, RECURSO);
        try {
            TransactionContext.begin();
            if (recetaDAO.encontrarPorID(id,true) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            recetaDAO.eliminar(id);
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

    private void validar(Receta receta) {
        Validacion.obligatorio(receta, "La receta");
        Validacion.obligatorio(receta.getAtencion(), "La atención médica asociada");
        Validacion.id(receta.getAtencion().getIdAtencion(), "La atención médica asociada");
        Validacion.obligatorio(receta.getFechaEmision(), "La fecha de emisión");
        Validacion.obligatorio(receta.getReceta(), "La lista de medicamentos");
        for (MedicamentoRecetado detalle : receta.getReceta()) {
            Validacion.obligatorio(detalle, "El detalle del medicamento recetado");
            Validacion.obligatorio(detalle.getMedicamento(), "El medicamento");
            Validacion.id(detalle.getMedicamento().getIdMedicamento(), "El medicamento");
            Validacion.textoObligatorio(detalle.getDosis(), "La dosis");
            Validacion.textoObligatorio(detalle.getDuracionTratamiento(), "La duración del tratamiento");
        }
    }
}
