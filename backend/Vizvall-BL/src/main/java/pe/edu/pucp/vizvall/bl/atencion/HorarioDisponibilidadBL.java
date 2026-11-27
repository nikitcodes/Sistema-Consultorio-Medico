package pe.edu.pucp.vizvall.bl.atencion;

import pe.edu.pucp.vizvall.bl.impl.Pmedico.SolicitudLoteDTO;
import pe.edu.pucp.vizvall.model.P_medico.SolicitudGeneracion;
import pe.edu.pucp.vizvall.model.P_medico.VistaPrevia;
import pe.edu.pucp.vizvall.model.atencion.HorarioDisponibilidad;

import java.time.LocalDate;
import java.util.List;

public interface HorarioDisponibilidadBL {
    List<HorarioDisponibilidad> listarTodos();
    HorarioDisponibilidad obtenerPorId(int id);
    void insertar(HorarioDisponibilidad horario);
    void actualizar(HorarioDisponibilidad horario);
    void eliminar(int id);

    List<HorarioDisponibilidad> listarDisponiblesPorMedicoYFecha(int idMedico, LocalDate fecha);

    VistaPrevia previsualizarHorarios(SolicitudGeneracion solicitud);
    int generarHorarios(SolicitudGeneracion solicitud);
    int guardarFranjas(SolicitudLoteDTO solicitud);
}