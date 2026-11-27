package pe.edu.pucp.vizvall.model.P_medico;

import java.util.ArrayList;
import java.util.List;

public class HorAdministrada {
    private final List<Tramo> franjas = new ArrayList<>();
    private final List<Tramo> descansos = new ArrayList<>();

    public List<Tramo> getFranjas() { return franjas; }
    public List<Tramo> getDescansos() { return descansos; }
}
