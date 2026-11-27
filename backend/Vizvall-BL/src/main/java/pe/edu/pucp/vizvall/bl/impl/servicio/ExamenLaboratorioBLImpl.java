package pe.edu.pucp.vizvall.bl.impl.servicio;

import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.servicio.ExamenLaboratorioBL;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.impl.servicio.ExamenLaboratorioDAOImpl;
import pe.edu.pucp.vizvall.dao.servicio.ExamenLaboratorioDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.servicio.ConsultaMedica;
import pe.edu.pucp.vizvall.model.servicio.ExamenLaboratorio;
import pe.edu.pucp.vizvall.model.servicio.ServicioMedico;

import java.sql.SQLException;
import java.util.List;

public class ExamenLaboratorioBLImpl implements ExamenLaboratorioBL {

    private final ExamenLaboratorioDAO examenDAO = new ExamenLaboratorioDAOImpl();
    private static final String RECURSO = "examen laboratorio";
    private static final String SUJETO = "El examen de laboratorio";
    @Override
    public List<ExamenLaboratorio> listarTodos() {
        try {
            return examenDAO.listar();
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public ExamenLaboratorio obtenerPorId(int id) {
        Validacion.id(id, SUJETO);
        try {
            ExamenLaboratorio examenLaboratorio = examenDAO.encontrarPorID(id);
            if (examenLaboratorio == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return examenLaboratorio;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void insertar(ExamenLaboratorio examen) {
        validar(examen);
        try {
            TransactionContext.begin();
            examenDAO.insertar(examen);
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
    public void actualizar(ExamenLaboratorio examen) {
        validar(examen);
        Validacion.id(examen.getIdServicio(), SUJETO);
        try {
            TransactionContext.begin();
            if (examenDAO.encontrarPorID(examen.getIdServicio()) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, examen.getIdServicio());
            }
            examenDAO.actualizar(examen);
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
            if (examenDAO.encontrarPorID(id) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            examenDAO.eliminar(id);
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


    private void validar(ExamenLaboratorio c) {
        Validacion.obligatorio(c, "El examen de laboratorio");
        Validacion.textoObligatorio(c.getCodigo(), "El código del servicio");
        Validacion.textoObligatorio(c.getNombre(), "El nombre del servicio");
        Validacion.noNegativo(c.getPrecioBase(), "El precio base");
        Validacion.obligatorio(c.getLaboratorioConvenio(), "El laboratorio en convenio");
        Validacion.id(c.getLaboratorioConvenio().getID(), "El laboratorio en convenio");
    }






}