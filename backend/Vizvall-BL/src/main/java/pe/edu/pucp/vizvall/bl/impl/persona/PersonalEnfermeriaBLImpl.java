package pe.edu.pucp.vizvall.bl.impl.persona;

import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.persona.PersonalEnfermeriaBL;

import pe.edu.pucp.vizvall.bl.seguridad.CuentaInicial;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.impl.persona.EmpleadoDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.PersonaDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.PersonalEnfermeriaDAOImpl;
import pe.edu.pucp.vizvall.dao.persona.EmpleadoDAO;
import pe.edu.pucp.vizvall.dao.persona.PersonalEnfermeriaDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.TipoPersona;
import pe.edu.pucp.vizvall.model.persona.PersonalEnfermeria;

import java.sql.SQLException;
import java.util.List;

public class PersonalEnfermeriaBLImpl implements PersonalEnfermeriaBL {

    private final PersonalEnfermeriaDAO enfermeraDAO = new PersonalEnfermeriaDAOImpl();
    private static final String RECURSO = "Enfermera(o)";
    private final PersonaDAOImpl personaDAO=new PersonaDAOImpl();
    private final EmpleadoDAO empleadoDAO=new EmpleadoDAOImpl();
    @Override
    public List<PersonalEnfermeria> listarTodos() {
        try {
            List<PersonalEnfermeria> lista = enfermeraDAO.listar();
            return lista;
        }catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }

    }

    @Override
    public PersonalEnfermeria obtenerPorId(int id) {
        Validacion.id(id, RECURSO);
        try {
            PersonalEnfermeria enfermera = enfermeraDAO.encontrarPorID(id);
            if(enfermera==null){
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return enfermera;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void insertar(PersonalEnfermeria enfermera) {
        validar(enfermera);
        try {
            TransactionContext.begin();
            if (personaDAO.existePorDni(enfermera.getDni(), enfermera.getId())) {
                throw FabricaExcepciones.duplicado("una persona con DNI " + enfermera.getDni());
            }
            if (empleadoDAO.existePorCodigoEmpleado(enfermera.getCodigoEmpleado(), 0)) {
                throw FabricaExcepciones.duplicado("un empleado con ese código");
            }
            enfermeraDAO.insertar(enfermera);
            CuentaInicial.asignar(enfermera.getId(), enfermera.getDni());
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
    public void actualizar(PersonalEnfermeria enfermera) {
        validar(enfermera);
        Validacion.id(enfermera.getId(),RECURSO);

        try {
            TransactionContext.begin();
            if (enfermeraDAO.encontrarPorID(enfermera.getId()) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, enfermera.getId());
            }
            if (personaDAO.existePorDni(enfermera.getDni(), enfermera.getId())) {
                throw FabricaExcepciones.duplicado("una persona con DNI " + enfermera.getDni());
            }
            if (empleadoDAO.existePorCodigoEmpleado(enfermera.getCodigoEmpleado(), enfermera.getId())) {
                throw FabricaExcepciones.duplicado("otro empleado con ese código");
            }
            enfermeraDAO.actualizar(enfermera);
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
            if(enfermeraDAO.encontrarPorID(id)==null){
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            enfermeraDAO.eliminar(id);
            TransactionContext.commit();
        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "eliminar", RECURSO);
        }catch (RuntimeException e){
            TransactionContext.rollback();
            throw e;
        }finally {
            TransactionContext.close();
        }

    }


    private void validar(PersonalEnfermeria enfermera) {
        Validacion.obligatorio(enfermera, RECURSO);
        Validacion.textoObligatorio(enfermera.getApellidos(),"Apellidos");
        Validacion.textoObligatorio(enfermera.getNombres(),"Nombre(s)");
        Validacion.dni(enfermera.getDni());
        Validacion.celularOpcional(enfermera.getTelefono());
        Validacion.correoOpcional(enfermera.getCorreo());
        Validacion.fechaNacimiento(enfermera.getFechaNacimiento());
        Validacion.noNegativo(enfermera.getSueldoBase(),"Sueldo base");
        Validacion.textoObligatorio(enfermera.getCodigoEmpleado(),"Codigo empleado");
        Validacion.textoObligatorio(enfermera.getTurnoAsignado(),"El turno asignado");
        Validacion.textoObligatorio(enfermera.getColegiaturaCEP(),"La colegiatura CEP");

    }

}