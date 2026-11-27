package pe.edu.pucp.vizvall.bl.impl.Pmedico;

import java.util.ArrayList;
import java.util.List;

public class SolicitudLoteDTO {
    private int idMedico;
    private List<FranjaFechaDTO> franjas = new ArrayList<>();

    public SolicitudLoteDTO() {}

    public SolicitudLoteDTO(int idMedico, List<FranjaFechaDTO> franjas) {
        this.idMedico = idMedico;
        this.franjas = franjas;
    }

    public int getIdMedico() { return idMedico; }
    public void setIdMedico(int idMedico) { this.idMedico = idMedico; }

    public List<FranjaFechaDTO> getFranjas() { return franjas; }
    public void setFranjas(List<FranjaFechaDTO> franjas) { this.franjas = franjas; }
}
