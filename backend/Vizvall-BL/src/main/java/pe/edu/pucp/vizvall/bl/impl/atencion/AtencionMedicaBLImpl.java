package pe.edu.pucp.vizvall.bl.impl.atencion;

import pe.edu.pucp.vizvall.bl.atencion.AtencionMedicaBL;
import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.atencion.AtencionMedicaDAO;
import pe.edu.pucp.vizvall.dao.impl.atencion.AtencionMedicaDAOImpl;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.AtencionMedica;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AtencionMedicaBLImpl implements AtencionMedicaBL {

    private final AtencionMedicaDAO atencionMedicaDAO = new AtencionMedicaDAOImpl();
    private static final String RECURSO = "atencion medica";

    @Override
    public List<AtencionMedica> listarTodos() {
        try {
            return atencionMedicaDAO.listar(true);
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public AtencionMedica obtenerPorId(int id) {
        Validacion.id(id, RECURSO);

        try {
            AtencionMedica atencionMedica =atencionMedicaDAO.encontrarPorID(id,true);
            if(atencionMedica==null){
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return atencionMedica;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void insertar(AtencionMedica atencionMedica) {
        validar(atencionMedica);

        try {
            TransactionContext.begin();
            atencionMedicaDAO.insertar(atencionMedica);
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
    public void actualizar(AtencionMedica atencionMedica) {
        validar(atencionMedica);
        Validacion.id(atencionMedica.getIdAtencion(),RECURSO);

        try {
            TransactionContext.begin();
            if (atencionMedicaDAO.encontrarPorID(atencionMedica.getIdAtencion(),true) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, atencionMedica.getIdAtencion());
            }
            atencionMedicaDAO.actualizar(atencionMedica);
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
            if(atencionMedicaDAO.encontrarPorID(id,true)==null){
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            atencionMedicaDAO.eliminar(id);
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

    private void validar(AtencionMedica a) {
        Validacion.obligatorio(a, RECURSO);
        Validacion.id(Validacion.obligatorio(a.getCitaAsociada(), "La cita asociada").getIdCita(),
                "La cita asociada");
        Validacion.id(Validacion.obligatorio(a.getTriaje(), "El triaje").getIdTriaje(),
                "El triaje");
        Validacion.id(Validacion.obligatorio(a.getHistoriaClinica(), "La historia clínica").getIdHistoriaClinica(),
                "La historia clínica");
    }

    @Override
    public AtencionMedica obtenerPorIdYPaciente(int idAtencion, int idPaciente) {
        Validacion.id(idAtencion, RECURSO);
        Validacion.id(idPaciente, "El paciente");
        try {
            AtencionMedica atencion = atencionMedicaDAO.encontrarPorID(idAtencion, true);
            boolean esDelPaciente = atencion != null
                    && atencion.getCitaAsociada() != null
                    && atencion.getCitaAsociada().getPaciente() != null
                    && atencion.getCitaAsociada().getPaciente().getId() == idPaciente;
            if (!esDelPaciente) {
                throw FabricaExcepciones.noEncontrado(RECURSO, idAtencion);
            }
            return atencion;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }
}