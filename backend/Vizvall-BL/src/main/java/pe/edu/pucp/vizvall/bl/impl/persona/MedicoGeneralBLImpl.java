package pe.edu.pucp.vizvall.bl.impl.persona;

import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.seguridad.CuentaInicial;
import pe.edu.pucp.vizvall.bl.persona.MedicoGeneralBL;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.impl.persona.EmpleadoDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.MedicoGeneralDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.PersonaDAOImpl;
import pe.edu.pucp.vizvall.dao.persona.EmpleadoDAO;
import pe.edu.pucp.vizvall.dao.persona.MedicoGeneralDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.EspecialidadMedica;
import pe.edu.pucp.vizvall.model.enums.TipoPersona;
import pe.edu.pucp.vizvall.model.persona.MedicoGeneral;

import java.sql.SQLException;
import java.util.List;

public class MedicoGeneralBLImpl implements MedicoGeneralBL {

    private final MedicoGeneralDAO medicoDAO = new MedicoGeneralDAOImpl();
    private static final String RECURSO = "Médico general";
    private final PersonaDAOImpl personaDAO=new PersonaDAOImpl();
    private final EmpleadoDAO empleadoDAO=new EmpleadoDAOImpl();

    @Override
    public void insertar(MedicoGeneral medico) {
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
    public MedicoGeneral obtenerPorId(int id) {
        Validacion.id(id, RECURSO);
        try {
            MedicoGeneral medico = medicoDAO.encontrarPorID(id,true);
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
    public void actualizar(MedicoGeneral medico) {

        validar(medico);
        Validacion.id(medico.getId(), RECURSO);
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

    private void validar(MedicoGeneral medico) {
        Validacion.obligatorio(medico.getEspecialidades(), "La especialidad del médico general");
        if (medico.getEspecialidades() != EspecialidadMedica.MEDICINA_GENERAL) {
            throw FabricaExcepciones.validacion("especialidad", "debe ser Medicina General para este tipo de médico");
        }
        Validacion.obligatorio(medico, RECURSO);
        Validacion.dni(medico.getDni());
        Validacion.textoObligatorio(medico.getNombres(), "Los nombres");
        Validacion.textoObligatorio(medico.getApellidos(), "Los apellidos");
        Validacion.fechaNacimiento(medico.getFechaNacimiento());
        Validacion.celularOpcional(medico.getTelefono());
        Validacion.correoOpcional(medico.getCorreo());
        Validacion.textoObligatorio(medico.getCodigoEmpleado(), "El código de empleado");
        Validacion.cmp(medico.getCmp());
        Validacion.noNegativo(medico.getSueldoBase(), "El sueldo base");
        Validacion.noNegativo(medico.getBonoPorEcografia(), "El bono por ecografía");
        Validacion.noNegativo(medico.getCantidadEcografiasMes(), "La cantidad de ecografías del mes");
    }

    @Override
    public List<MedicoGeneral> listarTodos() {
        try {
            return medicoDAO.listar(true);

        } catch (SQLException e) {

            throw FabricaExcepciones.traducir(e, "listar", RECURSO);

        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public List<MedicoGeneral> listarPorEspecialidad(EspecialidadMedica especialidad) {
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