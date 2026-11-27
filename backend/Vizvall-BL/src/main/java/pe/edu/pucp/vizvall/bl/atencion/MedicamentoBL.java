package pe.edu.pucp.vizvall.bl.atencion;

import pe.edu.pucp.vizvall.model.atencion.Medicamento;

import java.util.List;

public interface MedicamentoBL {
    List<Medicamento> listarTodos() ;
    Medicamento obtenerPorId(int id) ;
    void insertar(Medicamento medicamento) ;
    void actualizar(Medicamento medicamento) ;
    void eliminar(int id) ;
}
