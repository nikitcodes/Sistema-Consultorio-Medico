package pe.edu.pucp.vizvall.dao.laboratorio;

import pe.edu.pucp.vizvall.dao.DAO;
import pe.edu.pucp.vizvall.model.laboratorio.OrdenLaboratorio;

import java.sql.SQLException;
import java.util.List;

public interface OrdenLaboratorioDAO extends DAO<OrdenLaboratorio,Integer> {
    List<OrdenLaboratorio> listar() throws SQLException;
    OrdenLaboratorio encontrarPorID(Integer id) throws SQLException;
    void insertar(OrdenLaboratorio ordenLaboratorio) throws SQLException;
    void actualizar(OrdenLaboratorio ordenLaboratorio) throws SQLException;
    void eliminar(Integer id) throws SQLException;

    List<OrdenLaboratorio> listarPorPaciente(int idPaciente) throws SQLException;

    OrdenLaboratorio encontrarPorCodigoYPaciente(String codigoOrden, int idPaciente) throws SQLException;

}