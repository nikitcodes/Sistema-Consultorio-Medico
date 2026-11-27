package pe.edu.pucp.vizvall.bl.impl.laboratorio;

import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.excepciones.RecursoNoEncontradoExcepcion;
import pe.edu.pucp.vizvall.bl.laboratorio.OrdenLaboratorioBL;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.impl.laboratorio.OrdenLaboratorioDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.PacienteDAOImpl;
import pe.edu.pucp.vizvall.dao.laboratorio.OrdenLaboratorioDAO;
import pe.edu.pucp.vizvall.dao.persona.PacienteDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.laboratorio.OrdenLaboratorio;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrdenLaboratorioBLImpl implements OrdenLaboratorioBL {
    private final OrdenLaboratorioDAO ordenDAO = new OrdenLaboratorioDAOImpl();
    private static final String RECURSO = "orden de laboratorio";
    private static final String SUJETO = "La orden de laboratorio";

    @Override
    public List<OrdenLaboratorio> listarTodos() {
        try {
            return ordenDAO.listar();
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public OrdenLaboratorio obtenerPorId(int id) {
        Validacion.id(id, SUJETO);
        try {
            OrdenLaboratorio orden = ordenDAO.encontrarPorID(id);
            if (orden == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return orden;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void insertar(OrdenLaboratorio orden) {
        validar(orden);
        try {
            TransactionContext.begin();
            ordenDAO.insertar(orden);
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
    public void actualizar(OrdenLaboratorio orden) {
        validar(orden);
        Validacion.id(orden.getIdOrden(), SUJETO);
        try {
            TransactionContext.begin();
            if (ordenDAO.encontrarPorID(orden.getIdOrden()) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, orden.getIdOrden());
            }
            ordenDAO.actualizar(orden);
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
            if (ordenDAO.encontrarPorID(id) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            ordenDAO.eliminar(id);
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

    private void validar(OrdenLaboratorio orden) {
        Validacion.obligatorio(orden, SUJETO);
        Validacion.textoObligatorio(orden.getCodigoOrden(), "El código de orden");
        Validacion.id(Validacion.obligatorio(orden.getPaciente(), "El paciente").getId(),
                "El paciente");
        Validacion.id(Validacion.obligatorio(orden.getMedicoSolicitante(), "El médico solicitante").getId(),
                "El médico solicitante");
        Validacion.id(Validacion.obligatorio(orden.getExamen(), "El examen de laboratorio").getIdServicio(),
                "El examen de laboratorio");
        Validacion.obligatorio(orden.getEstadoMuestra(), "El estado de la muestra");
    }




    @Override
    public List<OrdenLaboratorio> listarPorPaciente(int idPaciente) {

        PacienteDAO pacienteDAO = new PacienteDAOImpl();
        Validacion.id(idPaciente, "El paciente");
        try {
            if (pacienteDAO.encontrarPorID(idPaciente) == null) {
                throw FabricaExcepciones.noEncontrado("paciente", idPaciente);
            }
            return ordenDAO.listarPorPaciente(idPaciente);
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public OrdenLaboratorio obtenerPorCodigoYPaciente(String codigoOrden, int idPaciente) {
        Validacion.textoObligatorio(codigoOrden, "El código de orden");
        Validacion.id(idPaciente, "El paciente");
        try {
            OrdenLaboratorio orden = ordenDAO.encontrarPorCodigoYPaciente(codigoOrden, idPaciente);
            if (orden == null) {

                throw new RecursoNoEncontradoExcepcion(
                        "No se encontró la orden de laboratorio " + codigoOrden + " para este paciente.");
            }
            return orden;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }
}