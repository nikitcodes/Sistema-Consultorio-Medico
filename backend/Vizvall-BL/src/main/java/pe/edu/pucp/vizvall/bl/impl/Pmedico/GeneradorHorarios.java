package pe.edu.pucp.vizvall.bl.impl.Pmedico;

import pe.edu.pucp.vizvall.model.P_medico.HorAdministrada;
import pe.edu.pucp.vizvall.model.P_medico.Tramo;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class GeneradorHorarios {

    public HorAdministrada generar(LocalTime inicio, LocalTime fin, int minutosPorCita) {
        HorAdministrada r = new HorAdministrada();
        int t = inicio.toSecondOfDay() / 60;
        int limite = fin.toSecondOfDay() / 60;

        while (t + minutosPorCita <= limite) {
            r.getFranjas().add(new Tramo(aHora(t), aHora(t + minutosPorCita)));
            t += minutosPorCita;
        }
        return r;
    }


    public List<LocalDate> fechasDelRango(LocalDate desde, LocalDate hasta, List<DayOfWeek> dias) {
        List<LocalDate> fechas = new ArrayList<>();
        for (LocalDate f = desde; !f.isAfter(hasta); f = f.plusDays(1)) {
            if (dias.contains(f.getDayOfWeek())) fechas.add(f);
        }
        return fechas;
    }

    private LocalTime aHora(int minutos) {
        return LocalTime.ofSecondOfDay(minutos * 60L);
    }
}
