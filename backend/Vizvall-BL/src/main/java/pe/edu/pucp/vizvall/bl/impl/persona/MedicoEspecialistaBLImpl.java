package pe.edu.pucp.vizvall.bl.impl.persona;

import pe.edu.pucp.vizvall.bl.excepciones.*;
import pe.edu.pucp.vizvall.bl.persona.MedicoEspecialistaBL;
import pe.edu.pucp.vizvall.bl.seguridad.CuentaInicial;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.impl.persona.EmpleadoDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.MedicoEspecialistaDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.PersonaDAOImpl;
import pe.edu.pucp.vizvall.dao.persona.EmpleadoDAO;
import pe.edu.pucp.vizvall.dao.persona.MedicoEspecialistaDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.EspecialidadMedica;
import pe.edu.pucp.vizvall.model.enums.TipoPersona;
import pe.edu.pucp.vizvall.model.persona.MedicoEspecialista;

import java.sql.SQLException;
import java.util.List;


public class MedicoEspecialistaBLImpl implements MedicoEspecialistaBL {

    private final MedicoEspecialistaDAO medicoDAO = new MedicoEspecialistaDAOImpl();
    private final PersonaDAOImpl personaDAO=new PersonaDAOImpl();
    private static final String RECURSO = "médico especialista";
    private final EmpleadoDAO empleadoDAO=new EmpleadoDAOImpl();
    @Override
    public void insertar(MedicoEspecialista medico) {
        validar(medico);
        try {
            TransactionContext.begin();
            if (personaDAO.existePorDni(medico.getDni(), 0)) {
                throw FabricaExcepciones.duplicado("una persona con DNI " + medico.getDni());
            }
            if (empleadoDAO.existePorCodigoEmpleado(medico.getCodigoEmpleado(), 0)) {
                throw FabricaExcepciones.duplicado("un empleado con ese código");
            }
            medicoDAO.insertar(medico);
            CuentaInicial.asignar(medico.getId(), medico.getDni());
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
    public MedicoEspecialista obtenerPorId(int id) {
        Validacion.id(id, RECURSO);
        try {
            MedicoEspecialista medico = medicoDAO.encontrarPorID(id,true);
            if (medico == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return medico;

        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);

        } finally {
            TransactionContext.close();
        }

    }

    @Override
    public void actualizar(MedicoEspecialista medico) {
        validar(medico);
        Validacion.id(medico.getId(),RECURSO);
        try {
            TransactionContext.begin();
            if (medicoDAO.encontrarPorID(medico.getId(),true) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, medico.getId());
            }
            if (personaDAO.existePorDni(medico.getDni(), medico.getId())) {
                throw FabricaExcepciones.duplicado("una persona con DNI " + medico.getDni());
            }
            if (empleadoDAO.existePorCodigoEmpleado(medico.getCodigoEmpleado(), medico.getId())) {
                throw FabricaExcepciones.duplicado("otro empleado con ese código");
            }
            medicoDAO.actualizar(medico);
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
            if (medicoDAO.encontrarPorID(id,true) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            medicoDAO.eliminar(id);
            TransactionContext.commit();

        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "eliminar", RECURSO);

        } catch (RuntimeException e){
            TransactionContext.rollback();
            throw e;
        }finally {
            TransactionContext.close();
        }
    }

    @Override
    public List<MedicoEspecialista> listarTodos() throws BLExcepcion {

        try {
            return medicoDAO.listar(true);
        } catch (SQLException e) {

            throw FabricaExcepciones.traducir(e, "listar", RECURSO);

        } finally {
            TransactionContext.close();
        }
    }

    private void validar(MedicoEspecialista medico) {
        Validacion.obligatorio(medico, RECURSO);
        Validacion.obligatorio(medico.getEspecialidades(), "La especialidad del médico especialista");
        if (!medico.getEspecialidades().isEsEspecialidadPura()) {
            throw FabricaExcepciones.validacion("especialidad", "debe corresponder a una especialidad distinta de Medicina General");
        }
        Validacion.dni(medico.getDni());
        Validacion.cmp(medico.getCmp());
        Validacion.celularOpcional(medico.getTelefono());
        Validacion.correoOpcional(medico.getCorreo());
        Validacion.rango(medico.getPorcentajeHonorario(), "El porcentaje de honorarios", 0.0, 100.0);
        Validacion.proporcion(medico.getPorcentajeHonorario(), "El porcentaje de honorarios");
        Validacion.textoObligatorio(medico.getNombres(), "Los nombres");
        Validacion.textoObligatorio(medico.getApellidos(), "Los apellidos");
        Validacion.fechaNacimiento(medico.getFechaNacimiento());
        Validacion.textoObligatorio(medico.getCodigoEmpleado(), "El codigo de empleado");
        Validacion.noNegativo(medico.getSueldoBase(), "El sueldo base");
    }

    @Override
    public List<MedicoEspecialista> listarPorEspecialidad(EspecialidadMedica especialidad) {
        Validacion.obligatorio(especialidad, "La especialidad");
        try {
            return medicoDAO.listarPorEspecialidad(especialidad, true);
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

}