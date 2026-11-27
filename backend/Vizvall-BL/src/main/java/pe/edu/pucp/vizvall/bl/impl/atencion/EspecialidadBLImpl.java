package pe.edu.pucp.vizvall.bl.impl.atencion;

import pe.edu.pucp.vizvall.bl.atencion.EspecialidadBL;
import pe.edu.pucp.vizvall.bl.excepciones.FabricaExcepciones;
import pe.edu.pucp.vizvall.dao.impl.persona.MedicoEspecialistaDAOImpl;
import pe.edu.pucp.vizvall.dao.impl.persona.MedicoGeneralDAOImpl;
import pe.edu.pucp.vizvall.dao.persona.MedicoEspecialistaDAO;
import pe.edu.pucp.vizvall.dao.persona.MedicoGeneralDAO;
import pe.edu.pucp.vizvall.dbmanager.TransactionContext;
import pe.edu.pucp.vizvall.model.enums.EspecialidadMedica;
import pe.edu.pucp.vizvall.model.persona.MedicoEspecialista;
import pe.edu.pucp.vizvall.model.persona.MedicoGeneral;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class EspecialidadBLImpl implements EspecialidadBL {

    private final MedicoGeneralDAO medicoGeneralDAO = new MedicoGeneralDAOImpl();
    private final MedicoEspecialistaDAO medicoEspecialistaDAO = new MedicoEspecialistaDAOImpl();
    private static final String RECURSO = "especialidades";

    @Override
    public List<EspecialidadMedica> listarDisponibles() {
        try {
            Set<EspecialidadMedica> set = EnumSet.noneOf(EspecialidadMedica.class);
            for (MedicoGeneral m : medicoGeneralDAO.listar(true)) {
                set.add(m.getEspecialidades());
            }
            for (MedicoEspecialista m : medicoEspecialistaDAO.listar(true)) {
                set.add(m.getEspecialidades());
            }
            return new ArrayList<>(set);
        } catch (SQLException e) {
            throw FabricaExcepciones.traducir(e, "listar", RECURSO);
        } finally {
            TransactionContext.close();
        }
    }
}
