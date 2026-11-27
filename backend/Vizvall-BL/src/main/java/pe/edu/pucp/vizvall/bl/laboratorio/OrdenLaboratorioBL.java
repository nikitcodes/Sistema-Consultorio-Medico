package pe.edu.pucp.vizvall.bl.laboratorio;

import pe.edu.pucp.vizvall.model.laboratorio.OrdenLaboratorio;

import java.util.List;

public interface OrdenLaboratorioBL {
    List<OrdenLaboratorio> listarTodos();
    OrdenLaboratorio obtenerPorId(int id);
    void insertar(OrdenLaboratorio orden);
    void actualizar(OrdenLaboratorio orden);
    void eliminar(int id);


    List<OrdenLaboratorio> listarPorPaciente(int idPaciente);

    OrdenLaboratorio obtenerPorCodigoYPaciente(String codigoOrden, int idPaciente);
}