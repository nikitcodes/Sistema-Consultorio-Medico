package pe.edu.pucp.vizvall.bl.impl.atencion;

import pe.edu.pucp.vizvall.bl.atencion.HorarioDisponibilidadBL;
import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.bl.impl.Pmedico.FranjaFechaDTO;
import pe.edu.pucp.vizvall.bl.impl.Pmedico.GeneradorHorarios;
import pe.edu.pucp.vizvall.bl.impl.Pmedico.SolicitudLoteDTO;
import pe.edu.pucp.vizvall.bl.validaciones.Validacion;
import pe.edu.pucp.vizvall.dao.atencion.HorarioDisponibilidadDAO;
import pe.edu.pucp.vizvall.dao.impl.atencion.HorarioDisponibilidadDAOImpl;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.P_medico.HorAdministrada;
import pe.edu.pucp.vizvall.model.P_medico.SolicitudGeneracion;
import pe.edu.pucp.vizvall.model.P_medico.Tramo;
import pe.edu.pucp.vizvall.model.P_medico.VistaPrevia;
import pe.edu.pucp.vizvall.model.atencion.HorarioDisponibilidad;
import pe.edu.pucp.vizvall.model.persona.MedicoEspecialista;
import pe.edu.pucp.vizvall.model.persona.Medico;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class HorarioDisponibilidadBLImpl implements HorarioDisponibilidadBL {
    private final HorarioDisponibilidadDAO horarioDAO = new HorarioDisponibilidadDAOImpl();
    private static final String RECURSO = "horario de disponibilidad";
    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");


    private final GeneradorHorarios generador = new GeneradorHorarios();


    private void validar(HorarioDisponibilidad h) {
        Validacion.obligatorio(h, RECURSO);
        Validacion.id(Validacion.obligatorio(h.getMedico(), "El médico").getId(), "El médico");
        Validacion.obligatorio(h.getFecha(), "La fecha");
        Validacion.horario(h.getHoraInicio(), h.getHoraFin());
    }

    @Override
    public List<HorarioDisponibilidad> listarTodos() {

        try {
            return horarioDAO.listar(true);
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public HorarioDisponibilidad obtenerPorId(int id) {
        Validacion.id(id, RECURSO);
        try {
            HorarioDisponibilidad horarioDisponibilidad = horarioDAO.bloquearPorId(id,true);
            if (horarioDisponibilidad == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            return horarioDisponibilidad;
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "consultar", RECURSO);
        } finally {
            TransactionContext.close();
        }

    }

    @Override
    public void insertar(HorarioDisponibilidad horario) {
        validar(horario);
        try {
            TransactionContext.begin();
            HorarioDisponibilidad choque = horarioDAO.buscarSolape(horario.getMedico().getId(), horario.getFecha(), horario.getHoraInicio(), horario.getHoraFin(), 0, true);
            if (choque != null) {
                throw FabricaExcepciones.reglaNegocio("El horario se cruza: " + choque.getHoraInicio() + " a " + choque.getHoraFin() + " para el " + choque.getFecha() + ".");
            }
            horarioDAO.insertar(horario);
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
    public void actualizar(HorarioDisponibilidad horario) {
        validar(horario);
        Validacion.id(horario.getIdHorario(), RECURSO);
        try {
            TransactionContext.begin();
            if (horarioDAO.encontrarPorID(horario.getIdHorario(),true) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, horario.getIdHorario());
            }
            horarioDAO.actualizar(horario);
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
            if (horarioDAO.bloquearPorId(id,true) == null) {
                throw FabricaExcepciones.noEncontrado(RECURSO, id);
            }
            horarioDAO.eliminar(id);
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
    public List<HorarioDisponibilidad> listarDisponiblesPorMedicoYFecha(int idMedico, LocalDate fecha) {
        Validacion.id(idMedico, "El médico");
        Validacion.obligatorio(fecha, "La fecha");
        if (!fecha.isAfter(LocalDate.now(ZONA_LIMA))) {
            throw FabricaExcepciones.reglaNegocio("Solo se pueden reservar citas desde el día siguiente.");
        }
        try {
            return horarioDAO.listarDisponiblesPorMedicoYFecha(idMedico, fecha, true);
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }



    private void validarSolicitud(SolicitudGeneracion s) {
        Validacion.obligatorio(s, "La solicitud");
        Validacion.id(s.getIdMedico(), "El médico");
        Validacion.horario(s.getHoraInicio(), s.getHoraFin());
        Validacion.rangoFechas(s.getFechaDesde(), s.getFechaHasta());
        Validacion.rango(s.getMinutosPorCita(), "La duración de la cita", 10, 120);
        if (s.getDiasSemana() == null || s.getDiasSemana().isEmpty()) {
            throw FabricaExcepciones.reglaNegocio("Elige al menos un día de la semana.");
        }
        if (!s.getFechaDesde().isAfter(LocalDate.now(ZONA_LIMA))) {
            throw FabricaExcepciones.reglaNegocio("Solo se pueden crear horarios desde el día siguiente.");
        }
        if (ChronoUnit.DAYS.between(s.getFechaDesde(), s.getFechaHasta()) > 62) {
            throw FabricaExcepciones.reglaNegocio("El rango no puede superar 62 días.");
        }
    }

    @Override
    public VistaPrevia previsualizarHorarios(SolicitudGeneracion s) {
        validarSolicitud(s);
        HorAdministrada dia = generador.generar(s.getHoraInicio(), s.getHoraFin(), s.getMinutosPorCita());
        if (dia.getFranjas().isEmpty()) {
            throw FabricaExcepciones.reglaNegocio("El rango horario es menor que una cita.");
        }
        List<LocalDate> fechas = generador.fechasDelRango(
                s.getFechaDesde(), s.getFechaHasta(), s.getDiasSemana());
        if (fechas.isEmpty()) {
            throw FabricaExcepciones.reglaNegocio("Ninguna fecha del rango cae en los días elegidos.");
        }
        return new VistaPrevia(fechas, dia);
    }

    @Override
    public int generarHorarios(SolicitudGeneracion s) {
        VistaPrevia vp = previsualizarHorarios(s); // valida y calcula; no toca la BD

        List<LocalTime> libres = s.getFranjasLibres() == null ? List.of() : s.getFranjasLibres();
        long aGuardar = vp.getResultado().getFranjas().stream()
                .filter(t -> !libres.contains(t.getInicio())).count();
        if (aGuardar == 0) {
            throw FabricaExcepciones.reglaNegocio("Dejaste todas las franjas libres; no hay nada que crear.");
        }

        Medico medico = new MedicoEspecialista();
        medico.setId(s.getIdMedico());
        int creadas = 0;
        try {
            TransactionContext.begin();
            for (LocalDate fecha : vp.getFechas()) {
                for (Tramo t : vp.getResultado().getFranjas()) {
                    if (libres.contains(t.getInicio())) continue;
                    HorarioDisponibilidad choque = horarioDAO.buscarSolape(
                            s.getIdMedico(), fecha, t.getInicio(), t.getFin(), 0, true);
                    if (choque != null) {
                        throw FabricaExcepciones.reglaNegocio("Se cruza con una franja existente el "
                                + fecha + " (" + choque.getHoraInicio() + " a " + choque.getHoraFin() + ").");
                    }
                    horarioDAO.insertar(new HorarioDisponibilidad(0, fecha, t.getInicio(), t.getFin(), medico));
                    creadas++;
                }
            }
            TransactionContext.commit();
            return creadas;
        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "generar", RECURSO);
        } catch (RuntimeException e) {
            TransactionContext.rollback();
            throw e;
        } finally {
            TransactionContext.close();
        }
    }

    @Override
    public int guardarFranjas(SolicitudLoteDTO s) {
        Validacion.obligatorio(s, "La solicitud");
        Validacion.id(s.getIdMedico(), "El médico");
        if (s.getFranjas() == null || s.getFranjas().isEmpty()) {
            throw FabricaExcepciones.reglaNegocio("Selecciona al menos una franja.");
        }
        if (s.getFranjas().size() > 1000) {
            throw FabricaExcepciones.reglaNegocio("Demasiadas franjas en una sola operación.");
        }
        LocalDate hoy = LocalDate.now(ZONA_LIMA);
        Medico medico = new MedicoEspecialista();
        medico.setId(s.getIdMedico());
        int creadas = 0;
        try {
            TransactionContext.begin();
            for (FranjaFechaDTO f : s.getFranjas()) {
                Validacion.obligatorio(f.getFecha(), "La fecha");
                Validacion.horario(f.getHoraInicio(), f.getHoraFin());
                if (!f.getFecha().isAfter(hoy)) {
                    throw FabricaExcepciones.reglaNegocio("Solo se pueden crear horarios desde el día siguiente.");
                }
                HorarioDisponibilidad choque = horarioDAO.buscarSolape(
                        s.getIdMedico(), f.getFecha(), f.getHoraInicio(), f.getHoraFin(), 0, true);
                if (choque != null) {
                    throw FabricaExcepciones.reglaNegocio("Se cruza con una franja existente el "
                            + f.getFecha() + " (" + choque.getHoraInicio() + " a " + choque.getHoraFin() + ").");
                }
                horarioDAO.insertar(new HorarioDisponibilidad(0, f.getFecha(), f.getHoraInicio(), f.getHoraFin(), medico));
                creadas++;
            }
            TransactionContext.commit();
            return creadas;
        } catch (SQLException e) {
            TransactionContext.rollback();
            throw FabricaExcepciones.traducir(e, "guardar", RECURSO);
        } catch (RuntimeException e) {
            TransactionContext.rollback();
            throw e;
        } finally {
            TransactionContext.close();
        }
    }
}