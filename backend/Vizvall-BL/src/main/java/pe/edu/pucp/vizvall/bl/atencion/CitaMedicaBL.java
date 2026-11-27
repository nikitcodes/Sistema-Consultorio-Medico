package pe.edu.pucp.vizvall.bl.atencion;

import pe.edu.pucp.vizvall.model.atencion.CitaMedica;
import pe.edu.pucp.vizvall.model.enums.MetodoPago;

import java.util.List;

public interface CitaMedicaBL {
    public List<CitaMedica> listarTodos()  ;
    public CitaMedica obtenerPorId(int id);
    public void insertar(CitaMedica citaMedica)  ;
    public void actualizar(CitaMedica citaMedica)  ;
    public void eliminar(int id)  ;


    //paciente
    public CitaMedica obtenerProximaConfirmada(int idPaciente);

    CitaMedica reservarCita(int idPaciente, int idHorario, MetodoPago metodoPago,
                            String referenciaOperacion, double montoPagado);

    List<CitaMedica> listarProcedimientosRealizados(int idPaciente);


    List<CitaMedica> listarPorPaciente(int idPaciente);

    CitaMedica obtenerPorIdYPaciente(int idCita, int idPaciente);
}
