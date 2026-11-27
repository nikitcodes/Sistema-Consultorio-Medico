package pe.edu.pucp.vizvall.bl.servicio;

import pe.edu.pucp.vizvall.model.servicio.ExamenLaboratorio;

import java.util.List;

public interface ExamenLaboratorioBL {
    List<ExamenLaboratorio> listarTodos();
    ExamenLaboratorio obtenerPorId(int id);
    void insertar(ExamenLaboratorio examen);
    void actualizar(ExamenLaboratorio examen);
    void eliminar(int id);
}