package pe.edu.pucp.vizvall.model.P_medico;

import java.time.LocalTime;

public class Tramo {
    private LocalTime inicio;
    private LocalTime fin;

    public Tramo() {
    }

    public Tramo(LocalTime inicio, LocalTime fin) {
        this.inicio = inicio;
        this.fin = fin;
    }

    public LocalTime getInicio() { return inicio; }
    public void setInicio(LocalTime inicio) { this.inicio = inicio; }
    public LocalTime getFin() { return fin; }
    public void setFin(LocalTime fin) { this.fin = fin; }
}
