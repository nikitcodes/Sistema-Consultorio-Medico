package pe.edu.pucp.vizvall.bl.servicio;

import pe.edu.pucp.vizvall.model.servicio.ServicioMedico;
import java.util.List;

public interface ServicioMedicoBL {
    List<ServicioMedico> listarTodos();
    ServicioMedico obtenerPorId(int id);
    void insertar(ServicioMedico servicio);
    void actualizar(ServicioMedico servicio);
    void eliminar(int id);
}