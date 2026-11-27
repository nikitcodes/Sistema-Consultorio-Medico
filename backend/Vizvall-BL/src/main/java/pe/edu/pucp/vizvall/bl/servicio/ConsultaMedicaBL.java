package pe.edu.pucp.vizvall.bl.servicio;

import pe.edu.pucp.vizvall.model.servicio.ConsultaMedica;

import java.util.List;

public interface ConsultaMedicaBL {
    List<ConsultaMedica> listarTodos();
    ConsultaMedica obtenerPorId(int id);
    void insertar(ConsultaMedica consulta);
    void actualizar(ConsultaMedica consulta);
    void eliminar(int id);

    ConsultaMedica obtenerPorMedico(int idMedico);
}