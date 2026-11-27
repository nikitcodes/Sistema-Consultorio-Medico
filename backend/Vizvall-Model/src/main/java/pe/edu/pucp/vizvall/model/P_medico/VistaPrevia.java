package pe.edu.pucp.vizvall.model.P_medico;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VistaPrevia {
    private List<LocalDate> fechas = new ArrayList<>();
    private HorAdministrada resultado;
    private int totalFranjas;

    public VistaPrevia() {}

    public VistaPrevia(List<LocalDate> fechas, HorAdministrada resultado) {
        this.fechas = fechas;
        this.resultado = resultado;
        this.totalFranjas = fechas.size() * resultado.getFranjas().size();
    }

    public List<LocalDate> getFechas() { return fechas; }
    public void setFechas(List<LocalDate> fechas) { this.fechas = fechas; }

    public HorAdministrada getResultado() { return resultado; }
    public void setResultado(HorAdministrada resultado) { this.resultado = resultado; }

    public int getTotalFranjas() { return totalFranjas; }
    public void setTotalFranjas(int totalFranjas) { this.totalFranjas = totalFranjas; }
}
