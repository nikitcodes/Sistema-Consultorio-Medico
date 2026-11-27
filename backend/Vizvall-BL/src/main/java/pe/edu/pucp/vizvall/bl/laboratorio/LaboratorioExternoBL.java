package pe.edu.pucp.vizvall.bl.laboratorio;

import pe.edu.pucp.vizvall.model.laboratorio.LaboratorioExterno;
import java.util.List;

public interface LaboratorioExternoBL {
    List<LaboratorioExterno> listarTodos();
    LaboratorioExterno obtenerPorId(int id);
    void insertar(LaboratorioExterno laboratorio);
    void actualizar(LaboratorioExterno laboratorio);
    void eliminar(int id);
}