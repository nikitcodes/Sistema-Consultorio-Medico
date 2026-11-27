package pe.edu.pucp.vizvall.bl.atencion;

import pe.edu.pucp.vizvall.model.atencion.AtencionMedica;

import java.sql.SQLException;
import java.util.List;

public interface AtencionMedicaBL {
    public List<AtencionMedica> listarTodos();
    public AtencionMedica obtenerPorId(int id)  ;
    public void insertar(AtencionMedica atencionMedica)  ;
    public void actualizar(AtencionMedica atencionMedica)  ;
    public void eliminar(int id) ;

    AtencionMedica obtenerPorIdYPaciente(int idAtencion, int idPaciente);
}
