package pe.edu.pucp.vizvall.bl.atencion;

import pe.edu.pucp.vizvall.model.atencion.HistoriaClinica;

import java.sql.SQLException;
import java.util.List;

public interface HistoriaClinicaBL {
    List<HistoriaClinica> listarTodos()  ;
    HistoriaClinica obtenerPorId(int id)  ;
    void insertar(HistoriaClinica historia)  ;
    void actualizar(HistoriaClinica historia)  ;
    void eliminar(int id)  ;


    HistoriaClinica obtenerPorPaciente(int idPaciente);
}