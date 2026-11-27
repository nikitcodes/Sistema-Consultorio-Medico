package pe.edu.pucp.vizvall.bl.impl.Pmedico;

import java.time.LocalDate;
import java.time.LocalTime;

public class FranjaFechaDTO {
    private LocalDate fecha;
    private LocalTime horaInicio;
    private LocalTime horaFin;

    public FranjaFechaDTO() {}

    public FranjaFechaDTO(LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) {
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }

    public LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }
}
