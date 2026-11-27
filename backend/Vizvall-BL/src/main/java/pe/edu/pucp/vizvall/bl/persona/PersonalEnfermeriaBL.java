package pe.edu.pucp.vizvall.bl.persona;

import pe.edu.pucp.vizvall.model.persona.PersonalEnfermeria;

import java.sql.SQLException;
import java.util.List;

public interface PersonalEnfermeriaBL {
    List<PersonalEnfermeria> listarTodos();

    PersonalEnfermeria obtenerPorId(int id);

    void insertar(PersonalEnfermeria enfermera);

    void actualizar(PersonalEnfermeria enfermera);

    void eliminar(int id);
}