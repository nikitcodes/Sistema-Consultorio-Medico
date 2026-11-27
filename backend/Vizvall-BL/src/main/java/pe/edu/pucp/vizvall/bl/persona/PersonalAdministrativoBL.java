package pe.edu.pucp.vizvall.bl.persona;

import pe.edu.pucp.vizvall.model.persona.PersonalAdministrativo;
import java.util.List;

public interface PersonalAdministrativoBL {
    List<PersonalAdministrativo> listarTodos();
    PersonalAdministrativo obtenerPorId(int id);
    void insertar(PersonalAdministrativo personal);
    void actualizar(PersonalAdministrativo personal);
    void eliminar(int id);
}