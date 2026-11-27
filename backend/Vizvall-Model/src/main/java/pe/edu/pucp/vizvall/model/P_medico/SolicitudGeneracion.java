package pe.edu.pucp.vizvall.model.P_medico;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class SolicitudGeneracion {
    private int idMedico;
    private LocalDate fechaDesde;
    private LocalDate fechaHasta;
    private List<DayOfWeek> diasSemana = new ArrayList<>();
    private LocalTime horaInicio;
    private LocalTime horaFin;
    private int minutosPorCita;
    private List<LocalTime> franjasLibres = new ArrayList<>();

    public SolicitudGeneracion() {}

    public int getIdMedico() { return idMedico; }
    public void setIdMedico(int idMedico) { this.idMedico = idMedico; }

    public LocalDate getFechaDesde() { return fechaDesde; }
    public void setFechaDesde(LocalDate fechaDesde) { this.fechaDesde = fechaDesde; }

    public LocalDate getFechaHasta() { return fechaHasta; }
    public void setFechaHasta(LocalDate fechaHasta) { this.fechaHasta = fechaHasta; }

    public List<DayOfWeek> getDiasSemana() { return diasSemana; }
    public void setDiasSemana(List<DayOfWeek> diasSemana) { this.diasSemana = diasSemana; }

    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }

    public LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }

    public int getMinutosPorCita() { return minutosPorCita; }
    public void setMinutosPorCita(int minutosPorCita) { this.minutosPorCita = minutosPorCita; }

    public List<LocalTime> getFranjasLibres() { return franjasLibres; }
    public void setFranjasLibres(List<LocalTime> franjasLibres) { this.franjasLibres = franjasLibres; }
}
