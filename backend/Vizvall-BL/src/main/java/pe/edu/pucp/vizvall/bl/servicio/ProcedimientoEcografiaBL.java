package pe.edu.pucp.vizvall.bl.servicio;

import pe.edu.pucp.vizvall.model.servicio.ProcedimientoEcografia;

import java.sql.SQLException;
import java.util.List;

public interface ProcedimientoEcografiaBL {
    List<ProcedimientoEcografia> listarTodos()  ;
    ProcedimientoEcografia obtenerPorId(int id)  ;
    void insertar(ProcedimientoEcografia ecografia)  ;
    void actualizar(ProcedimientoEcografia ecografia)  ;
    void eliminar(int id)  ;
}