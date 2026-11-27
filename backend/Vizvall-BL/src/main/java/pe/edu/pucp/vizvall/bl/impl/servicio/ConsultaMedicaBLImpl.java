package pe.edu.pucp.vizvall.bl.impl.servicio;

import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.servicio.ConsultaMedicaBL;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.impl.servicio.ConsultaMedicaDAOImpl;
import pe.edu.pucp.vizvall.dao.servicio.ConsultaMedicaDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.servicio.ConsultaMedica;
import pe.edu.pucp.vizvall.model.servicio.ServicioMedico;

import java.sql.SQLException;
import java.util.List;

public class ConsultaMedicaBLImpl implements ConsultaMedicaBL {

    private final ConsultaMedicaDAO consultaDAO = new ConsultaMedicaDAOImpl();
    private static final String RECURSO = "consulta médica";
    private static final String SUJETO = "La consulta médica";


    @Override
    public List<ConsultaMedica> listarTodos() {
        try {
            return consultaDAO.listar();
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public ConsultaMedica obtenerPorId(int id) {
        Validacion.id(id, SUJETO);
        try {
            ConsultaMedica consulta = consultaDAO.encontrarPorID(id);
            if (consulta == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return consulta;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void insertar(ConsultaMedica consulta) {
        validar(consulta);
        try {
            TransactionContext.begin();
            consultaDAO.insertar(consulta);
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
    public void actualizar(ConsultaMedica consulta) {
        validar(consulta);
        Validacion.id(consulta.getIdServicio(), SUJETO);
        try {
            TransactionContext.begin();
            if (consultaDAO.encontrarPorID(consulta.getIdServicio()) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, consulta.getIdServicio());
            }
            consultaDAO.actualizar(consulta);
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
            if (consultaDAO.encontrarPorID(id) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            consultaDAO.eliminar(id);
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


    private void validar(ConsultaMedica c) {
        Validacion.obligatorio(c, "El servicio");
        Validacion.textoObligatorio(c.getCodigo(), "El código del servicio");
        Validacion.textoObligatorio(c.getNombre(), "El nombre del servicio");
        Validacion.noNegativo(c.getPrecioBase(), "El precio base");
        Validacion.obligatorio(c.getEspecialidad(), "La especialidad");
        Validacion.id(Validacion.obligatorio(c.getMedicoAsignado(), "El médico asignado").getId(),
                "El médico asignado");
    }

    @Override
    public ConsultaMedica obtenerPorMedico(int idMedico) {
        Validacion.id(idMedico, "El médico");
        try {
            ConsultaMedica consulta = consultaDAO.buscarPorMedico(idMedico);
            if (consulta == null) {
                throw FabricaExcepciones.noEncontrado("consulta médica del médico", idMedico);
            }
            return consulta;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", "consulta médica");
        } finally {
            TransactionContext.close();
        }
    }
}