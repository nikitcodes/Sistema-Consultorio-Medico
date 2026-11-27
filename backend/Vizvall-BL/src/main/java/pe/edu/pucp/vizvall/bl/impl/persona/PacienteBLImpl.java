package pe.edu.pucp.vizvall.bl.impl.persona;

import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.seguridad.CuentaInicial;
import pe.edu.pucp.vizvall.bl.persona.PacienteBL;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.atencion.HistoriaClinicaDAO;
import pe.edu.pucp.vizvall.dao.impl.atencion.HistoriaClinicaDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.PersonaDAOImpl;
import pe.edu.pucp.vizvall.dao.persona.PacienteDAO;
import pe.edu.pucp.vizvall.dao.impl.persona.PacienteDAOImpl;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.HistoriaClinica;
import pe.edu.pucp.vizvall.model.enums.AntecedenteMedico;
import pe.edu.pucp.vizvall.model.enums.TipoPersona;
import pe.edu.pucp.vizvall.model.persona.MedicoEspecialista;
import pe.edu.pucp.vizvall.model.persona.Paciente;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PacienteBLImpl implements PacienteBL {
    private final PacienteDAO pacienteDAO = new PacienteDAOImpl();
    private static final String RECURSO = "Paciente";
    private final PersonaDAOImpl personaDAO=new PersonaDAOImpl();
    private final HistoriaClinicaDAO historiaClinicaDAO = new HistoriaClinicaDAOImpl();
    @Override
    public List<Paciente> listarPacientes() {
        try {
            return pacienteDAO.listar();
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void insertar(Paciente paciente) {
        validar(paciente);
        try {
            TransactionContext.begin();
            if (personaDAO.existePorDni(paciente.getDni(), 0)) {
                throw FabricaExcepciones.duplicado("una persona con DNI " + paciente.getDni());
            }
            pacienteDAO.insertar(paciente);
            CuentaInicial.asignar(paciente.getId(), paciente.getDni());

            HistoriaClinica historia = new HistoriaClinica();
            historia.setPaciente(paciente);
            historia.setFechaApertura(LocalDate.now());
            historia.setAntecedente(AntecedenteMedico.NINGUNO);
            historiaClinicaDAO.insertar(historia);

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
    public Paciente obtenerPorId(int id) {
        Validacion.id(id, RECURSO);

        try {
            Paciente p = pacienteDAO.encontrarPorID(id);
            if (p == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return p;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void eliminar(int id) {
        Validacion.id(id, RECURSO);
        try {
            TransactionContext.begin();
            if (pacienteDAO.encontrarPorID(id) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            pacienteDAO.eliminar(id);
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
    public void actualizar(Paciente paciente) {
        validar(paciente);
        Validacion.id(paciente.getId(),RECURSO);
        try {
            TransactionContext.begin();
            if (pacienteDAO.encontrarPorID(paciente.getId()) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, paciente.getId());
            }
            if (personaDAO.existePorDni(paciente.getDni(), paciente.getId())) {
                throw FabricaExcepciones.duplicado("una persona con DNI " + paciente.getDni());
            }
            pacienteDAO.actualizar(paciente);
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

    private void validar(Paciente p) {
        Validacion.obligatorio(p, RECURSO);
        Validacion.textoObligatorio(p.getNombres(), "Los nombres");
        Validacion.textoObligatorio(p.getApellidos(), "Los apellidos");
        Validacion.dni(p.getDni());
        Validacion.fechaNacimiento(p.getFechaNacimiento());
        Validacion.celularOpcional(p.getTelefono());
        Validacion.correoOpcional(p.getCorreo());
    }


}
