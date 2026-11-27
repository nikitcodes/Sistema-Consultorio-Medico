package pe.edu.pucp.vizvall.bl.atencion;

import pe.edu.pucp.vizvall.model.atencion.Receta;

import java.util.List;

public interface RecetaBL {
    List<Receta> listarTodos() ;
    Receta obtenerPorId(int id) ;
    void insertar(Receta receta) ;
    void actualizar(Receta receta) ;
    void eliminar(int id) ;
}
