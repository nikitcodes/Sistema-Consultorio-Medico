package pe.edu.pucp.vizvall.dao.atencion;

import pe.edu.pucp.vizvall.model.atencion.MedicamentoRecetado;

import java.sql.SQLException;
import java.util.List;


public interface MedicamentoRecetadoDAO {
    List<MedicamentoRecetado> listarPorReceta(int idReceta) throws SQLException;
    void insertar(int idReceta, MedicamentoRecetado modelo) throws SQLException;
    void actualizar(int idReceta, MedicamentoRecetado modelo) throws SQLException;
    void eliminar(int idReceta, int idMedicamento) throws SQLException;
    void eliminarPorReceta(int idReceta) throws SQLException;
    MedicamentoRecetado obtenerPorId(int idMedicamento, int idReceta) throws SQLException;
}
