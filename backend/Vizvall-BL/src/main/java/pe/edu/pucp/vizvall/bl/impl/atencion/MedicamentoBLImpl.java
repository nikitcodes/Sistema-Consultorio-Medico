package pe.edu.pucp.vizvall.bl.impl.atencion;

import pe.edu.pucp.vizvall.bl.atencion.MedicamentoBL;
import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.atencion.MedicamentoDAO;
import pe.edu.pucp.vizvall.dao.impl.atencion.MedicamentoDAOImpl;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.HorarioDisponibilidad;
import pe.edu.pucp.vizvall.model.atencion.Medicamento;

import java.sql.SQLException;
import java.util.List;

public class MedicamentoBLImpl implements MedicamentoBL {
    private MedicamentoDAO medicamentodao = new MedicamentoDAOImpl();
    private static final String RECURSO = "medicamento";
    @Override
    public List<Medicamento> listarTodos() {
        try {
            return medicamentodao.listar();
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public Medicamento obtenerPorId(int id) {
        Validacion.id(id, RECURSO);
        try {
            Medicamento medicamento = medicamentodao.encontrarPorID(id);
            if (medicamento == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return medicamento;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }

    }

    @Override
    public void insertar(Medicamento medicamento) {
        validar(medicamento);
        try {
            TransactionContext.begin();
            medicamentodao.insertar(medicamento);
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
    public void actualizar(Medicamento medicamento) {
        validar(medicamento);
        Validacion.id(medicamento.getIdMedicamento(), RECURSO);
        try {
            TransactionContext.begin();
            if (medicamentodao.encontrarPorID(medicamento.getIdMedicamento()) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, medicamento.getIdMedicamento());
            }
            medicamentodao.actualizar(medicamento);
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
            if (medicamentodao.encontrarPorID(id) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            medicamentodao.eliminar(id);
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

    private void validar(Medicamento m) {
        Validacion.obligatorio(m, RECURSO);
        Validacion.textoObligatorio(m.getNombreMedicamento(), "El nombre del medicamento");
        Validacion.textoObligatorio(m.getPresentacion(), "La presentación del medicamento");
        Validacion.textoObligatorio(m.getConcentracion(), "La concentración del medicamento");
    }

}
