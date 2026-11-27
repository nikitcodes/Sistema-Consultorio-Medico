package pe.edu.pucp.vizvall.bl.atencion;

import pe.edu.pucp.vizvall.model.atencion.Triaje;

import java.sql.SQLException;
import java.util.List;

public interface TriajeBL {
    List<Triaje> listarTodos() ;
    Triaje obtenerPorId(int id)  ;
    void insertar(Triaje triaje)  ;
    void actualizar(Triaje triaje)  ;
    void eliminar(int id)  ;
}