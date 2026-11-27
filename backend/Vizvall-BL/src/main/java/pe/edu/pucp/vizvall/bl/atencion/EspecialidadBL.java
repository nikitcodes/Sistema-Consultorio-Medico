package pe.edu.pucp.vizvall.bl.atencion;

import pe.edu.pucp.vizvall.model.enums.EspecialidadMedica;

import java.util.List;

public interface EspecialidadBL {

    List<EspecialidadMedica> listarDisponibles();
}
