package pe.edu.pucp.vizvall.bl.atencion;

import pe.edu.pucp.vizvall.model.atencion.DiagnosticoAtencion;
import java.util.List;

public interface DiagnosticoAtencionBL {
    List<DiagnosticoAtencion> listarTodos();
    List<DiagnosticoAtencion> listarPorAtencion(int idAtencion);
    DiagnosticoAtencion obtenerPorId(int id);
    void insertar(DiagnosticoAtencion diagnosticoAtencion);
    void actualizar(DiagnosticoAtencion diagnosticoAtencion);
    void eliminar(int id);
}