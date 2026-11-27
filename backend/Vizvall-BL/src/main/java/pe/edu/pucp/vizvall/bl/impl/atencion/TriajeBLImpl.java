package pe.edu.pucp.vizvall.bl.impl.atencion;

import pe.edu.pucp.vizvall.bl.atencion.TriajeBL;
import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.atencion.TriajeDAO;
import pe.edu.pucp.vizvall.dao.impl.atencion.TriajeDAOImpl;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.Triaje;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TriajeBLImpl implements TriajeBL {
    private final TriajeDAO triajeDAO = new TriajeDAOImpl();
    private static final String RECURSO = "triaje";
    private static final String CLASE = "El triaje";

    private void validar(Triaje t) {
        Validacion.obligatorio(t, CLASE);
        Validacion.id(Validacion.obligatorio(t.getEnfermeroResponsable(), "El enfermero responsable").getId(),
                "El enfermero responsable");
        Validacion.id(Validacion.obligatorio(t.getPaciente(), "El paciente").getId(), "El paciente");
        Validacion.positivo(t.getPesoKg(), "El peso");
        Validacion.positivo(t.getTallaMetros(), "La talla");
        Validacion.presionArterialOpcional(t.getPresionArterial());
        Validacion.rango(t.getTemperaturaCelsius(), "La temperatura (°C)", 30.0, 45.0);
        Validacion.rango(t.getFrecuenciaCardiacaLpm(), "La frecuencia cardíaca (lpm)", 20, 300);
    }

    @Override
    public List<Triaje> listarTodos() {
        try {
            return triajeDAO.listar();
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }

    }

    @Override
    public Triaje obtenerPorId(int id) {
        Validacion.id(id, CLASE);
        try {
            Triaje triaje = triajeDAO.encontrarPorID(id);
            if (triaje == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return triaje;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }

    }

    @Override
    public void insertar(Triaje triaje) {
        validar(triaje);
        try {
            TransactionContext.begin();
            triajeDAO.insertar(triaje);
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
    public void actualizar(Triaje triaje) {
        validar(triaje);
        Validacion.id(triaje.getIdTriaje(), CLASE);
        try {
            TransactionContext.begin();
            if (triajeDAO.encontrarPorID(triaje.getIdTriaje()) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, triaje.getIdTriaje());
            }
            triajeDAO.actualizar(triaje);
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
        Validacion.id(id, CLASE);
        try {
            TransactionContext.begin();
            if (triajeDAO.encontrarPorID(id) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            triajeDAO.eliminar(id);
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