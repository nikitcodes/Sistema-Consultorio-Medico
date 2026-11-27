package pe.edu.pucp.vizvall.bl.atencion;

import pe.edu.pucp.vizvall.model.atencion.DiagnosticoCie10;

import java.sql.SQLException;
import java.util.List;

public interface DiagnosticoCie10BL {
    List<DiagnosticoCie10> listarTodos()  ;

    DiagnosticoCie10 obtenerPorId(int id)  ;

    void insertar(DiagnosticoCie10 diagnostico)  ;

    void actualizar(DiagnosticoCie10 diagnostico)  ;

    void eliminar(int id)  ;
}