package pe.edu.pucp.vizvall.bl.impl.atencion;

import pe.edu.pucp.vizvall.bl.atencion.HistoriaClinicaBL;
import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.excepciones.RecursoNoEncontradoExcepcion;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.atencion.HistoriaClinicaDAO;
import pe.edu.pucp.vizvall.dao.impl.atencion.HistoriaClinicaDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.PacienteDAOImpl;
import pe.edu.pucp.vizvall.dao.persona.PacienteDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.AtencionMedica;
import pe.edu.pucp.vizvall.model.atencion.HistoriaClinica;
import pe.edu.pucp.vizvall.model.enums.AntecedenteMedico;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HistoriaClinicaBLImpl implements HistoriaClinicaBL {
    private final HistoriaClinicaDAO historiaDAO = new HistoriaClinicaDAOImpl();
    private static final String RECURSO = "historia clinica";


    private void validar(HistoriaClinica h) {
        Validacion.obligatorio(h, RECURSO);
        Validacion.id(Validacion.obligatorio(h.getPaciente(), "El paciente de la historia clínica").getId(), "El paciente de la historia clínica");
        Validacion.obligatorio(h.getFechaApertura(), "La fecha de apertura");
        Validacion.obligatorio(h.getAntecedente(), "El antecedente médico");
    }

    @Override
    public List<HistoriaClinica> listarTodos() {
        try {
            return historiaDAO.listar(true);
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public HistoriaClinica obtenerPorId(int id) {
        Validacion.id(id, RECURSO);

        try {
            HistoriaClinica historia = historiaDAO.encontrarPorID(id,true);
            if (historia == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return historia;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void insertar(HistoriaClinica historia) {
        Validacion.obligatorio(historia,RECURSO);
        if (historia.getFechaApertura() == null) historia.setFechaApertura(LocalDate.now());
        if (historia.getAntecedente() == null)   historia.setAntecedente(AntecedenteMedico.NINGUNO);
        validar(historia);
        try {
            TransactionContext.begin();
            historiaDAO.insertar(historia);
            TransactionContext.commit();
        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "insertar", RECURSO);
        }catch (RuntimeException e) {
            TransactionContext.rollback();
            throw e;
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void actualizar(HistoriaClinica historia)   {
        validar(historia);
        Validacion.id(historia.getIdHistoriaClinica(), RECURSO);
        try {
            TransactionContext.begin();
            if (historiaDAO.encontrarPorID(historia.getIdHistoriaClinica(),true) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, historia.getIdHistoriaClinica());
            }
            historiaDAO.actualizar(historia);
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
            if (historiaDAO.encontrarPorID(id,true) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            historiaDAO.eliminar(id);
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




    @Override
    public HistoriaClinica obtenerPorPaciente(int idPaciente) {
        PacienteDAO pacienteDAO = new PacienteDAOImpl();

        Validacion.id(idPaciente, "El paciente");
        try {
            if (pacienteDAO.encontrarPorID(idPaciente) == null) {
                throw FabricaExcepciones.noEncontrado("paciente", idPaciente);
            }
            HistoriaClinica historia = historiaDAO.encontrarPorPaciente(idPaciente, true);
            if (historia == null) {
                throw new RecursoNoEncontradoExcepcion("El paciente no tiene una historia clínica registrada.");
            }

            historia.getAtenciones().sort(Comparator.comparing(AtencionMedica::getFechaHora,
                            Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
            return historia;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }
}