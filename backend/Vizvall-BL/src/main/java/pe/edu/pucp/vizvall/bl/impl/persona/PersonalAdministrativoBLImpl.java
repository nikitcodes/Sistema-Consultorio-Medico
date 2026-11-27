package pe.edu.pucp.vizvall.bl.impl.persona;

import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.persona.PersonalAdministrativoBL;
import pe.edu.pucp.vizvall.bl.seguridad.CuentaInicial;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.impl.persona.EmpleadoDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.PersonaDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.PersonalAdministrativoDAOImpl;
import pe.edu.pucp.vizvall.dao.persona.EmpleadoDAO;
import pe.edu.pucp.vizvall.dao.persona.PersonalAdministrativoDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.TipoPersona;
import pe.edu.pucp.vizvall.model.persona.MedicoEspecialista;
import pe.edu.pucp.vizvall.model.persona.PersonalAdministrativo;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PersonalAdministrativoBLImpl implements PersonalAdministrativoBL {
    private final PersonalAdministrativoDAO adminDAO = new PersonalAdministrativoDAOImpl();
    private static final String RECURSO = "administrador";
    private final PersonaDAOImpl personaDAO=new PersonaDAOImpl();
    private final EmpleadoDAO empleadoDAO=new EmpleadoDAOImpl();
    @Override
    public List<PersonalAdministrativo> listarTodos() {
        try {
            return adminDAO.listar();
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public PersonalAdministrativo obtenerPorId(int id) {
        Validacion.id(id, RECURSO);
        try {
            PersonalAdministrativo p = adminDAO.encontrarPorID(id);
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
    public void insertar(PersonalAdministrativo admin) {
        validar(admin);
        try {
            TransactionContext.begin();
            if (personaDAO.existePorDni(admin.getDni(), admin.getId())) {
                throw FabricaExcepciones.duplicado("una persona con DNI " + admin.getDni());
            }
            if (empleadoDAO.existePorCodigoEmpleado(admin.getCodigoEmpleado(), 0)) {
                throw FabricaExcepciones.duplicado("un empleado con ese código");
            }
            adminDAO.insertar(admin);
            CuentaInicial.asignar(admin.getId(), admin.getDni());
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
    public void actualizar(PersonalAdministrativo admin) {
        validar(admin);
        Validacion.id(admin.getId(),RECURSO);
        try {
            TransactionContext.begin();
            if (adminDAO.encontrarPorID(admin.getId()) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, admin.getId());
            }
            if (personaDAO.existePorDni(admin.getDni(), 0)) {
                throw FabricaExcepciones.duplicado("una persona con DNI " + admin.getDni());
            }
            if (empleadoDAO.existePorCodigoEmpleado(admin.getCodigoEmpleado(), admin.getId())) {
                throw FabricaExcepciones.duplicado("otro empleado con ese código");
            }
            adminDAO.actualizar(admin);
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
            if (adminDAO.encontrarPorID(id) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            adminDAO.eliminar(id);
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

    private void validar(PersonalAdministrativo p) {
        Validacion.obligatorio(p, RECURSO);
        Validacion.textoObligatorio(p.getApellidos(),"Apellidos");
        Validacion.textoObligatorio(p.getNombres(),"Nombre(s)");
        Validacion.dni(p.getDni());
        Validacion.celularOpcional(p.getTelefono());
        Validacion.correoOpcional(p.getCorreo());
        Validacion.fechaNacimiento(p.getFechaNacimiento());
        Validacion.noNegativo(p.getSueldoBase(),"Sueldo base");
        Validacion.textoObligatorio(p.getCodigoEmpleado(),"Codigo empleado");
        Validacion.noNegativo(p.getBonificacionGestion(),"Bonificacion por gestion");
        Validacion.obligatorio(p.getCargo(),"El cargo");
    }
}