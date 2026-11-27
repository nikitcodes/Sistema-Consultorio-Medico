package pe.edu.pucp.vizvall.bl.impl.pago;

import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.pago.PagoBL;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.atencion.CitaMedicaDAO;
import pe.edu.pucp.vizvall.dao.atencion.HorarioDisponibilidadDAO;
import pe.edu.pucp.vizvall.dao.impl.atencion.HorarioDisponibilidadDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.PersonalAdministrativoDAOImpl;
import pe.edu.pucp.vizvall.dao.persona.PersonalAdministrativoDAO;
import pe.edu.pucp.vizvall.model.atencion.HorarioDisponibilidad;
import pe.edu.pucp.vizvall.dao.impl.atencion.CitaMedicaDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.pago.InfoPagoClinicaDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.pago.PagoDAOImpl;
import pe.edu.pucp.vizvall.dao.pago.InfoPagoClinicaDAO;
import pe.edu.pucp.vizvall.dao.pago.PagoDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.atencion.CitaMedica;
import pe.edu.pucp.vizvall.model.enums.EstadoCita;
import pe.edu.pucp.vizvall.model.enums.EstadoPago;
import pe.edu.pucp.vizvall.model.enums.MetodoPago;
import pe.edu.pucp.vizvall.model.enums.RazonCasoPago;
import pe.edu.pucp.vizvall.model.pago.InfoPagoClinica;
import pe.edu.pucp.vizvall.model.pago.Pago;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class PagoBLImpl implements PagoBL {
    private final PagoDAO pagoDAO = new PagoDAOImpl();
    private final InfoPagoClinicaDAO infoPagoDAO = new InfoPagoClinicaDAOImpl();
    private final CitaMedicaDAO citaMedicaDAO = new CitaMedicaDAOImpl();
    private final HorarioDisponibilidadDAO horarioDAO = new HorarioDisponibilidadDAOImpl();
    private final PersonalAdministrativoDAO adminDAO = new PersonalAdministrativoDAOImpl();
    private static final String RECURSO = "pago";
    private static final String SUJETO = "El pago";
    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");

    @Override
    public List<Pago> listarTodos() {
        try {
            return pagoDAO.listar();
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public Pago obtenerPorId(int id) {
        Validacion.id(id, SUJETO);
        try {
            Pago pago = pagoDAO.encontrarPorID(id);
            if (pago == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return pago;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void insertar(Pago pago) {
        validar(pago);
        try {
            TransactionContext.begin();
            pagoDAO.insertar(pago);
            TransactionContext.commit();
        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "registrar", RECURSO);
        } catch (RuntimeException e) {
            TransactionContext.rollback();
            throw e;
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public void actualizar(Pago pago) {
        validar(pago);
        Validacion.id(pago.getIdPago(), SUJETO);
        try {
            TransactionContext.begin();
            if (pagoDAO.encontrarPorID(pago.getIdPago()) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, pago.getIdPago());
            }
            pagoDAO.actualizar(pago);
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
            if (pagoDAO.encontrarPorID(id) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            pagoDAO.eliminar(id);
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
    public Pago registrarEvidenciaPago(int idPago, String referenciaOperacion, String comprobanteUrl, String comprobanteHash) {
        Validacion.id(idPago, SUJETO);
        Validacion.textoObligatorio(referenciaOperacion, "El código de operación");

        try {
            TransactionContext.begin();
            Pago pago = pagoDAO.encontrarPorID(idPago);
            if (pago == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, idPago);
            }

            EstadoPago actual = pago.getEstadoPago();
            if (actual != EstadoPago.PENDIENTE && actual != EstadoPago.EN_VERIFICACION
                    && actual != EstadoPago.RECHAZADO) {
                throw FabricaExcepciones.reglaNegocio(
                        "El pago ya está en estado " + actual + " y no admite una nueva evidencia.");
            }

            if (pago.getMetodoPago() == MetodoPago.YAPE || pago.getMetodoPago() == MetodoPago.PLIN) {
                Validacion.digitosExactos(referenciaOperacion, "El código de operación", 6);
            }

            Pago existenteRef = pagoDAO.encontrarPorMetodoYReferencia(pago.getMetodoPago(), referenciaOperacion);
            if (existenteRef != null && existenteRef.getIdPago() != idPago) {
                throw FabricaExcepciones.reglaNegocio(
                        "El código de operación ya fue utilizado en otro pago registrado (OPERACION_DUPLICADA).");
            }

            if (comprobanteHash != null && !comprobanteHash.isBlank()) {
                Pago existenteHash = pagoDAO.encontrarPorHashComprobante(comprobanteHash);
                if (existenteHash != null && existenteHash.getIdPago() != idPago) {
                    throw FabricaExcepciones.reglaNegocio(
                            "El comprobante subido ya pertenece a otra transacción (OPERACION_DUPLICADA).");
                }
            }

            LocalDateTime ahora = LocalDateTime.now(ZONA_LIMA);
            if (pago.getFechaLimiteVerificacion() != null && ahora.isAfter(pago.getFechaLimiteVerificacion())) {
                pago.setRazonCaso(RazonCasoPago.RESERVA_VENCIDA_CON_PAGO);
                pago.setReferenciaOperacion(referenciaOperacion);
                pago.setComprobanteUrl(comprobanteUrl);
                pago.setComprobanteHash(comprobanteHash);
                pago.setEstadoPago(EstadoPago.EN_VERIFICACION);
                pago.setFechaPago(ahora);
                pagoDAO.actualizar(pago);
                marcarCitaEnVerificacion(idPago);
                TransactionContext.commit();
                return pago;
            }

            pago.setReferenciaOperacion(referenciaOperacion);
            pago.setComprobanteUrl(comprobanteUrl);
            pago.setComprobanteHash(comprobanteHash);
            pago.setEstadoPago(EstadoPago.EN_VERIFICACION);
            pago.setRazonCaso(RazonCasoPago.NINGUNO);
            pago.setFechaPago(ahora);

            pagoDAO.actualizar(pago);
            marcarCitaEnVerificacion(idPago);
            TransactionContext.commit();
            return pago;
        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "registrar evidencia", RECURSO);
        } catch (RuntimeException e) {
            TransactionContext.rollback();
            throw e;
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public Pago validarPagoAdmin(int idPago, int idAdmin, EstadoPago nuevoEstado, RazonCasoPago razonCaso, String nota, Double montoAprobado) {
        Validacion.id(idPago, SUJETO);
        Validacion.id(idAdmin, "El administrador revisor");
        Validacion.obligatorio(nuevoEstado, "El nuevo estado del pago");

        if (nuevoEstado == EstadoPago.PENDIENTE || nuevoEstado == EstadoPago.REEMBOLSADO) {
            throw FabricaExcepciones.reglaNegocio("Estado no permitido en la validación: " + nuevoEstado);
        }

        if (nuevoEstado == EstadoPago.RECHAZADO) {
            Validacion.textoObligatorio(nota, "El motivo de rechazo");
        }

        try {
            TransactionContext.begin();
            Pago pago = pagoDAO.encontrarPorID(idPago);
            if (pago == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, idPago);
            }

            if (adminDAO.encontrarPorID(idAdmin) == null) {
                throw FabricaExcepciones.noEncontrado("el administrador", idAdmin);
            }
            if (pago.getEstadoPago() == EstadoPago.REEMBOLSADO) {
                throw FabricaExcepciones.reglaNegocio("El pago ya fue reembolsado y no se puede modificar.");
            }

            LocalDateTime ahora = LocalDateTime.now(ZONA_LIMA);
            pago.setAdminRevisorId(idAdmin);
            pago.setFechaRevision(ahora);
            pago.setNotaRevision(nota != null ? nota : "Validación administrativa");
            pago.setRazonCaso(razonCaso != null ? razonCaso : RazonCasoPago.NINGUNO);

            double monto = (montoAprobado != null && montoAprobado > 0) ? montoAprobado : pago.getMontoReserva();
            if (monto > 0) {
                pago.setMontoReserva(monto);
            }

            if (nuevoEstado == EstadoPago.PAGADO_TOTAL) {
                if (monto < pago.getMontoTotal()) {
                    pago.setEstadoPago(EstadoPago.ADELANTO_PAGADO);
                } else if (monto > pago.getMontoTotal()) {
                    double diferencia = monto - pago.getMontoTotal();
                    pago.setMontoReserva(pago.getMontoTotal());
                    pago.setMontoReembolsado(diferencia);
                    pago.setEstadoPago(EstadoPago.POR_REEMBOLSAR);
                    pago.setRazonCaso(RazonCasoPago.DEVOLUCION_PENDIENTE);
                } else {
                    pago.setEstadoPago(EstadoPago.PAGADO_TOTAL);
                }
            } else {
                pago.setEstadoPago(nuevoEstado);
            }

            pagoDAO.actualizar(pago);

            CitaMedica cita = citaMedicaDAO.obtenerPorPagoId(idPago);
            if (cita != null) {
                EstadoPago estadoFinal = pago.getEstadoPago();
                boolean pagoAceptado = estadoFinal == EstadoPago.PAGADO_TOTAL
                        || estadoFinal == EstadoPago.ADELANTO_PAGADO
                        || (estadoFinal == EstadoPago.POR_REEMBOLSAR
                            && pago.getRazonCaso() == RazonCasoPago.DEVOLUCION_PENDIENTE);
                if (pagoAceptado) {

                    cita.setEstadoCita(EstadoCita.CONFIRMADA);
                    cita.setObservaciones("Pago verificado y confirmado por administración");
                    citaMedicaDAO.actualizar(cita);
                } else if (estadoFinal == EstadoPago.RECHAZADO || estadoFinal == EstadoPago.EN_VERIFICACION) {
                    if (cita.getEstadoCita() == EstadoCita.CONFIRMADA) {
                        cita.setEstadoCita(EstadoCita.PENDIENTE);
                    }
                    cita.setObservaciones(estadoFinal == EstadoPago.RECHAZADO
                            ? "Pago rechazado: " + pago.getNotaRevision()
                            : "En verificación de pago por administración");
                    citaMedicaDAO.actualizar(cita);
                } else if (estadoFinal == EstadoPago.POR_REEMBOLSAR) {

                    cita.setEstadoCita(EstadoCita.CANCELADA);
                    cita.setObservaciones("Cita cancelada: pago por reembolsar");
                    citaMedicaDAO.actualizar(cita);
                    liberarHorario(cita);
                }
            }

            TransactionContext.commit();
            return pago;
        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "validar pago", RECURSO);
        } catch (RuntimeException e) {
            TransactionContext.rollback();
            throw e;
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public Pago procesarReembolso(int idPago, int idAdmin, double monto, String nota) {
        Validacion.id(idPago, SUJETO);
        Validacion.id(idAdmin, "El administrador");
        Validacion.positivo(monto, "El monto de reembolso");

        try {
            TransactionContext.begin();
            Pago pago = pagoDAO.encontrarPorID(idPago);
            if (pago == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, idPago);
            }

            if (pago.getEstadoPago() != EstadoPago.POR_REEMBOLSAR) {
                throw FabricaExcepciones.reglaNegocio(
                        "Solo se puede reembolsar un pago en estado POR_REEMBOLSAR (actual: " + pago.getEstadoPago() + ").");
            }
            if (adminDAO.encontrarPorID(idAdmin) == null) {
                throw FabricaExcepciones.noEncontrado("el administrador", idAdmin);
            }

            pago.setMontoReembolsado(monto);
            pago.setFechaReembolso(LocalDateTime.now(ZONA_LIMA));
            pago.setAdminRevisorId(idAdmin);
            pago.setEstadoPago(EstadoPago.REEMBOLSADO);
            pago.setNotaRevision(nota != null ? nota : "Reembolso procesado");

            pagoDAO.actualizar(pago);
            TransactionContext.commit();
            return pago;
        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "procesar reembolso", RECURSO);
        } catch (RuntimeException e) {
            TransactionContext.rollback();
            throw e;
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public List<Pago> listarPorEstado(EstadoPago estado) {
        Validacion.obligatorio(estado, "El estado del pago");
        try {
            return pagoDAO.listarPorEstado(estado);
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar por estado", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public List<Pago> listarPendientesVerificacion() {
        return listarPorEstado(EstadoPago.EN_VERIFICACION);
    }

    @Override
    public List<Pago> listarBandejaPorReembolsar() {
        return listarPorEstado(EstadoPago.POR_REEMBOLSAR);
    }

    @Override
    public List<Pago> listarPagosEstancados(int minutosLimite) {
        try {
            List<Pago> enVerificacion = pagoDAO.listarPorEstado(EstadoPago.EN_VERIFICACION);
            List<Pago> estancados = new ArrayList<>();
            LocalDateTime limite = LocalDateTime.now(ZONA_LIMA).minusMinutes(minutosLimite);
            for (Pago p : enVerificacion) {
                if (p.getFechaPago() != null && p.getFechaPago().isBefore(limite)) {
                    estancados.add(p);
                }
            }
            return estancados;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar estancados", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public List<InfoPagoClinica> listarInfoPagoClinica() {
        try {
            return infoPagoDAO.listar();
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar canales de pago", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public InfoPagoClinica obtenerInfoPagoClinica(MetodoPago metodo) {
        Validacion.obligatorio(metodo, "El método de pago");
        try {
            InfoPagoClinica info = infoPagoDAO.obtenerPorMetodo(metodo);
            if (info == null) {
                throw FabricaExcepciones.noEncontrado("información de pago para " + metodo.name(), 0);
            }
            return info;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar canal de pago", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    private void marcarCitaEnVerificacion(int idPago) throws SQLException {
        CitaMedica cita = citaMedicaDAO.obtenerPorPagoId(idPago);
        if (cita != null) {
            cita.setObservaciones("En verificación de pago por administración");
            citaMedicaDAO.actualizar(cita);
        }
    }

    private void liberarHorario(CitaMedica cita) throws SQLException {
        if (cita.getMedico() == null || cita.getFechaCita() == null || cita.getHoraCita() == null) {
            return;
        }
        for (HorarioDisponibilidad h : horarioDAO.listarPorIdMedico(cita.getMedico().getId(), false)) {
            if (cita.getFechaCita().equals(h.getFecha()) && cita.getHoraCita().equals(h.getHoraInicio())) {
                horarioDAO.liberar(h.getIdHorario());
                return;
            }
        }
    }

    private void validar(Pago pago) {
        Validacion.obligatorio(pago, SUJETO);
        Validacion.textoObligatorio(pago.getCodigoTransaccion(), "El código de transacción");
        Validacion.noNegativo(pago.getMontoTotal(), "El monto total");
        Validacion.noNegativo(pago.getMontoReserva(), "El monto de reserva");
        Validacion.noNegativo(pago.getMontoDescuento(), "El monto de descuento");
        Validacion.obligatorio(pago.getMetodoPago(), "El método de pago");
        Validacion.obligatorio(pago.getEstadoPago(), "El estado del pago");
    }
}
