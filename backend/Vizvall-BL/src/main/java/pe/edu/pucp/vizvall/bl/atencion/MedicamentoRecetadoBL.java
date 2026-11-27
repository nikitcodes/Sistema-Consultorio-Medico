package pe.edu.pucp.vizvall.bl.atencion;

import pe.edu.pucp.vizvall.model.atencion.MedicamentoRecetado;

import java.util.List;

public interface MedicamentoRecetadoBL {
    List<MedicamentoRecetado> listarPorReceta(int idReceta) ;
    void insertar(int idReceta, MedicamentoRecetado medicamentoRecetado) ;
    void actualizar(int idReceta, MedicamentoRecetado medicamentoRecetado) ;
    void eliminar(int idReceta, int idMedicamento) ;
}
