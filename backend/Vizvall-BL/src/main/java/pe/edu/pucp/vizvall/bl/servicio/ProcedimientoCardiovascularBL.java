package pe.edu.pucp.vizvall.bl.servicio;

import pe.edu.pucp.vizvall.model.servicio.ProcedimientoCardiovascular;

import java.util.List;

public interface ProcedimientoCardiovascularBL {
    List<ProcedimientoCardiovascular> listarTodos()  ;
    ProcedimientoCardiovascular obtenerPorId(int id)  ;
    void insertar(ProcedimientoCardiovascular procedimiento)  ;
    void actualizar(ProcedimientoCardiovascular procedimiento)  ;
    void eliminar(int id)  ;
}