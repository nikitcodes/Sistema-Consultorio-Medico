package pe.edu.pucp.vizvall.bl.impl.atencion;

import pe.edu.pucp.vizvall.bl.atencion.MedicamentoRecetadoBL;
import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.atencion.MedicamentoRecetadoDAO;
import pe.edu.pucp.vizvall.dao.impl.atencion.MedicamentoRecetadoDAOImpl;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.MedicamentoRecetado;

import java.sql.SQLException;
import java.util.List;

import static pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones.noEncontrado;

public class MedicamentoRecetadoBLImpl implements MedicamentoRecetadoBL {
    private MedicamentoRecetadoDAO medicamentorecetadodao = new MedicamentoRecetadoDAOImpl();
    private static final String RECURSO = "medicamento recetado";
    @Override
    public List<MedicamentoRecetado> listarPorReceta(int idReceta) {
        Validacion.id(idReceta,"La receta medica");
        try {
            return medicamentorecetadodao.listarPorReceta(idReceta);
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar por receta", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void insertar(int idReceta, MedicamentoRecetado medicamentoRecetado) {
        Validacion.id(idReceta, "La receta médica");
        validar(medicamentoRecetado);
        try {
            TransactionContext.begin();
            medicamentorecetadodao.insertar(idReceta, medicamentoRecetado);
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
    public void actualizar(int idReceta, MedicamentoRecetado medicamentoRecetado) {
        Validacion.id(idReceta, "La receta médica");
        validar(medicamentoRecetado);
        int idMedicamento = medicamentoRecetado.getMedicamento().getIdMedicamento();
        try {
            TransactionContext.begin();
            if (medicamentorecetadodao.obtenerPorId(idMedicamento, idReceta) == null) {
                throw FabricaExcepciones.noEncontrado("medicamento dentro de la receta con ID " + idReceta, idMedicamento);

            }
            medicamentorecetadodao.actualizar(idReceta, medicamentoRecetado);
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
    public void eliminar(int idReceta, int idMedicamento) {
        Validacion.id(idReceta, "La receta médica");
        Validacion.id(idMedicamento, "El medicamento");
        try {
            TransactionContext.begin();
            if (medicamentorecetadodao.obtenerPorId(idMedicamento, idReceta) == null) {
                throw FabricaExcepciones.noEncontrado("medicamento dentro de la receta con ID " + idReceta, idMedicamento);
            }
            medicamentorecetadodao.eliminar(idReceta, idMedicamento);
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

    private void validar(MedicamentoRecetado m) {
        Validacion.obligatorio(m, RECURSO);
        Validacion.id(Validacion.obligatorio(m.getMedicamento(), "El medicamento").getIdMedicamento(),
                "El medicamento");
        Validacion.textoObligatorio(m.getDosis(), "La dosis");
        Validacion.textoObligatorio(m.getDuracionTratamiento(), "La duración del tratamiento");
    }

}
