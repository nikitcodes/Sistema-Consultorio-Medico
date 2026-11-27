package pe.edu.pucp.vizvall.bl.impl.atencion;

import pe.edu.pucp.vizvall.bl.atencion.CitaMedicaBL;
import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.atencion.CitaMedicaDAO;
import pe.edu.pucp.vizvall.dao.atencion.HorarioDisponibilidadDAO;
import pe.edu.pucp.vizvall.dao.impl.atencion.CitaMedicaDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.atencion.HorarioDisponibilidadDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.pago.PagoDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.PacienteDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.servicio.ConsultaMedicaDAOImpl;
import pe.edu.pucp.vizvall.dao.pago.PagoDAO;
import pe.edu.pucp.vizvall.dao.persona.PacienteDAO;
import pe.edu.pucp.vizvall.dao.servicio.ConsultaMedicaDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.AtencionMedica;
import pe.edu.pucp.vizvall.model.atencion.CitaMedica;
import pe.edu.pucp.vizvall.model.atencion.HorarioDisponibilidad;
import pe.edu.pucp.vizvall.model.enums.EstadoCita;
import pe.edu.pucp.vizvall.model.enums.EstadoPago;
import pe.edu.pucp.vizvall.model.enums.MetodoPago;
import pe.edu.pucp.vizvall.model.pago.Pago;
import pe.edu.pucp.vizvall.model.persona.Paciente;
import pe.edu.pucp.vizvall.model.servicio.ConsultaMedica;
import pe.edu.pucp.vizvall.model.servicio.ProcedimientoCardiovascular;
import pe.edu.pucp.vizvall.model.servicio.ProcedimientoEcografia;
import pe.edu.pucp.vizvall.model.servicio.ServicioMedico;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class CitaMedicaBLImpl implements CitaMedicaBL {
    private CitaMedicaDAO citaMedicaDAO = new CitaMedicaDAOImpl();
    private static final String RECURSO = "cita medica";
    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");
    private final PacienteDAO pacienteDAO = new PacienteDAOImpl();


    @Override
    public List<CitaMedica> listarTodos() {
        try {
            return citaMedicaDAO.listar();
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }

    }

    @Override
    public CitaMedica obtenerPorId(int id) {
        Validacion.id(id, RECURSO);
        try {
            CitaMedica citaMedica =citaMedicaDAO.encontrarPorID(id);
            if(citaMedica==null){
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return citaMedica;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void insertar(CitaMedica citaMedica) {
        validar(citaMedica);
        try {
            TransactionContext.begin();
            citaMedicaDAO.insertar(citaMedica);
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
    public void actualizar(CitaMedica citaMedica) {
        validar(citaMedica);
        Validacion.id(citaMedica.getIdCita(),RECURSO);
        try {
            TransactionContext.begin();
            if (citaMedicaDAO.encontrarPorID(citaMedica.getIdCita()) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, citaMedica.getIdCita());
            }
            citaMedicaDAO.actualizar(citaMedica);
            TransactionContext.commit();
        } catch (SQLException e) {

            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "actualizar", RECURSO);
        }catch (RuntimeException e) {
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
            if(citaMedicaDAO.encontrarPorID(id)==null){
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            citaMedicaDAO.eliminar(id);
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

    private void validar(CitaMedica c) {

        Validacion.obligatorio(c, "La cita médica");
        Validacion.textoObligatorio(c.getCodigoCita(), "El código de cita");
        Validacion.obligatorio(c.getPaciente(), "El paciente");
        Validacion.id(c.getPaciente().getId(), "El paciente");
        Validacion.obligatorio(c.getMedico(), "El médico");
        Validacion.id(c.getMedico().getId(), "El médico");
        Validacion.obligatorio(c.getServicioMedico(), "El servicio médico");
        Validacion.id(c.getServicioMedico().getIdServicio(), "El servicio médico");
        Validacion.obligatorio(c.getFechaCita(), "La fecha de la cita");
        Validacion.obligatorio(c.getHoraCita(), "La hora de la cita");
        Validacion.obligatorio(c.getEstadoCita(), "El estado de la cita");

    }



    @Override
    public CitaMedica obtenerProximaConfirmada(int idPaciente) {
        Validacion.id(idPaciente, "El paciente");
        LocalDateTime ahora = LocalDateTime.now(ZONA_LIMA);
        try {
            if (pacienteDAO.encontrarPorID(idPaciente) == null) {
                throw FabricaExcepciones.noEncontrado("paciente", idPaciente);
            }

            return citaMedicaDAO.obtenerProximaConfirmadaPorPaciente(
                    idPaciente, ahora.toLocalDate(), ahora.toLocalTime());
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }


    private final HorarioDisponibilidadDAO horarioDAO = new HorarioDisponibilidadDAOImpl();
    private final ConsultaMedicaDAO consultaMedicaDAO = new ConsultaMedicaDAOImpl();
    private final PagoDAO pagoDAO = new PagoDAOImpl();

    @Override
    public CitaMedica reservarCita(int idPaciente, int idHorario, MetodoPago metodoPago,
                                   String referenciaOperacion, double montoPagado) {
        Validacion.id(idPaciente, "El paciente");
        Validacion.id(idHorario, "El horario");
        Validacion.obligatorio(metodoPago, "El método de pago");
        Validacion.textoObligatorio(referenciaOperacion, "La referencia de operación");
        if (metodoPago == MetodoPago.YAPE || metodoPago == MetodoPago.PLIN) {
            Validacion.digitosExactos(referenciaOperacion, "El código de aprobación", 6);
        }
        Validacion.positivo(montoPagado, "El monto pagado");

        try {
            TransactionContext.begin();

            Paciente paciente = pacienteDAO.encontrarPorID(idPaciente);
            if (paciente == null) {
                throw FabricaExcepciones.noEncontrado("paciente", idPaciente);
            }
            HorarioDisponibilidad horario = horarioDAO.bloquearPorId(idHorario, true);
            if (horario == null) {
                throw FabricaExcepciones.noEncontrado("horario de disponibilidad", idHorario);
            }
            if (horario.getEstaReservado()) {
                throw FabricaExcepciones.reglaNegocio(
                        "El horario ya fue reservado por otro paciente. Elige otro.");
            }
            if (!horario.getFecha().isAfter(LocalDate.now(ZONA_LIMA))) {
                throw FabricaExcepciones.reglaNegocio("Solo se pueden reservar citas desde el día siguiente.");
            }

            ConsultaMedica consulta = consultaMedicaDAO.buscarPorMedico(horario.getMedico().getId());
            if (consulta == null) {
                throw FabricaExcepciones.reglaNegocio("El médico no tiene una consulta médica registrada.");
            }
            double total = consulta.getPrecioBase();
            if (montoPagado > total) {
                throw FabricaExcepciones.reglaNegocio("El monto pagado no puede superar el costo de la cita.");
            }


            Pago pagoExistente = pagoDAO.encontrarPorMetodoYReferencia(metodoPago, referenciaOperacion);
            if (pagoExistente != null) {
                throw FabricaExcepciones.reglaNegocio(
                        "El código de operación ya fue utilizado en otro pago registrado (OPERACION_DUPLICADA).");
            }

            String codigoCita = generarCodigoCita();

            Pago pago = new Pago();
            pago.setCodigoTransaccion("TX-" + codigoCita);
            pago.setMontoTotal(total);
            pago.setMontoReserva(montoPagado);
            pago.setMontoDescuento(0.0);
            pago.setMetodoPago(metodoPago);
            pago.setEstadoPago(EstadoPago.EN_VERIFICACION);
            pago.setReferenciaOperacion(referenciaOperacion);
            pago.setFechaPago(LocalDateTime.now(ZONA_LIMA));
            pago.setFechaLimiteVerificacion(LocalDateTime.now(ZONA_LIMA).plusHours(2));
            pago.setRazonCaso(pe.edu.pucp.vizvall.model.enums.RazonCasoPago.NINGUNO);
            pagoDAO.insertar(pago);                       // asigna idPago

            CitaMedica cita = new CitaMedica();
            cita.setCodigoCita(codigoCita);
            cita.setPaciente(paciente);
            cita.setMedico(horario.getMedico());
            cita.setServicioMedico(consulta);
            cita.setFechaCita(horario.getFecha());
            cita.setHoraCita(horario.getHoraInicio());
            cita.setEstadoCita(EstadoCita.PENDIENTE);
            cita.setPago(pago);
            cita.setObservaciones("En verificación de pago por administración");
            validar(cita);
            citaMedicaDAO.insertar(cita);
            horario.setEstaReservado(true);
            horarioDAO.actualizar(horario);

            CitaMedica creada = citaMedicaDAO.encontrarPorID(cita.getIdCita());  // clase completa
            TransactionContext.commit();
            return creada;
        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "reservar", RECURSO);
        } catch (RuntimeException e) {
            TransactionContext.rollback();
            throw e;
        } finally {
            TransactionContext.close();
        }
    }

    private String generarCodigoCita() {
        return String.format("CIT-%06d", ThreadLocalRandom.current().nextInt(1_000_000));
    }


    @Override
    public List<CitaMedica> listarProcedimientosRealizados(int idPaciente) {
        Validacion.id(idPaciente, "El paciente");
        try {
            if (pacienteDAO.encontrarPorID(idPaciente) == null) {
                throw FabricaExcepciones.noEncontrado("paciente", idPaciente);
            }
            List<CitaMedica> realizados = new ArrayList<>();
            for (CitaMedica c : citaMedicaDAO.listarPorPaciente(idPaciente)) {
                ServicioMedico s = c.getServicioMedico();
                boolean esProcedimiento = s instanceof ProcedimientoEcografia
                        || s instanceof ProcedimientoCardiovascular;
                if (esProcedimiento && c.getEstadoCita() == EstadoCita.ATENDIDA) {
                    realizados.add(c);
                }
            }
            realizados.sort(Comparator.comparing(CitaMedica::getFechaCita)
                    .thenComparing(CitaMedica::getHoraCita).reversed());
            return realizados;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public List<CitaMedica> listarPorPaciente(int idPaciente) {
        Validacion.id(idPaciente, "El paciente");
        try {
            if (pacienteDAO.encontrarPorID(idPaciente) == null) {
                throw FabricaExcepciones.noEncontrado("paciente", idPaciente);
            }
            List<CitaMedica> citas = citaMedicaDAO.listarPorPaciente(idPaciente);

            return citas;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        }

        finally {
            TransactionContext.close();
        }


    }

    @Override
    public CitaMedica obtenerPorIdYPaciente(int idCita, int idPaciente) {
        Validacion.id(idCita, RECURSO);
        Validacion.id(idPaciente, "El paciente");
        try {
            CitaMedica cita = citaMedicaDAO.obtenerPorIdYPaciente(idCita, idPaciente);
            if (cita == null) {

                throw FabricaExcepciones.noEncontrado(RECURSO, idCita);
            }
            return cita;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }
}
