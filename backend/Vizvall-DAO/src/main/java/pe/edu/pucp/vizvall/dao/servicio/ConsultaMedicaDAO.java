package pe.edu.pucp.vizvall.dao.servicio;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.servicio.ConsultaMedica;

import java.sql.SQLException;
import java.util.List;

public interface ConsultaMedicaDAO extends DAO<ConsultaMedica, Integer> {
    List<ConsultaMedica> listar() throws SQLException;// lista de consultas
    ConsultaMedica encontrarPorID(Integer id) throws SQLException; // busca ´por id
    void insertar(ConsultaMedica modelo) throws SQLException; // registra una nueva
    void actualizar(ConsultaMedica modelo) throws SQLException; //modifica los datos
    void eliminar(Integer id) throws SQLException;//los elimina

    ConsultaMedica buscarPorMedico(int idMedico) throws SQLException;
}