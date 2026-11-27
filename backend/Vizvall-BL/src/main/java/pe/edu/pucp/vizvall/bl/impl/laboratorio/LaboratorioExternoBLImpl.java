package pe.edu.pucp.vizvall.bl.impl.laboratorio;

import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.laboratorio.LaboratorioExternoBL;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.impl.laboratorio.LaboratorioExternoDAOImpl;
import pe.edu.pucp.vizvall.dao.laboratorio.LaboratorioExternoDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.laboratorio.LaboratorioExterno;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LaboratorioExternoBLImpl implements LaboratorioExternoBL {
    private final LaboratorioExternoDAO labDAO = new LaboratorioExternoDAOImpl();
    private static final String RECURSO = "laboratorio externo";
    private static final String CLASE = "El laboratorio externo";
    @Override
    public List<LaboratorioExterno> listarTodos() {
        try {
            return labDAO.listar();
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public LaboratorioExterno obtenerPorId(int id) {
        Validacion.id(id, CLASE);
        try {
            LaboratorioExterno lab = labDAO.encontrarPorID(id);
            if (lab == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return lab;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void insertar(LaboratorioExterno lab) {
        validar(lab);
        try {
            TransactionContext.begin();
            labDAO.insertar(lab);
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
    public void actualizar(LaboratorioExterno lab) {
        validar(lab);
        Validacion.id(lab.getID(), CLASE);
        try {
            TransactionContext.begin();
            if (labDAO.encontrarPorID(lab.getID()) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, lab.getID());
            }
            labDAO.actualizar(lab);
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
            if (labDAO.encontrarPorID(id) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            labDAO.eliminar(id);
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

    private void validar(LaboratorioExterno lab) {
        Validacion.obligatorio(lab, CLASE);
        Validacion.ruc(lab.getRUC());
        Validacion.textoObligatorio(lab.getRazonSocial(), "La razón social");
        Validacion.celularOpcional(lab.getTelefono());
    }
}