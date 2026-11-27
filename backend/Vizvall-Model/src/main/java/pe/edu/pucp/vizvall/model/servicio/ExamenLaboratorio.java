package pe.edu.pucp.vizvall.model.servicio;

import pe.edu.pucp.vizvall.model.enums.*;
import pe.edu.pucp.vizvall.model.laboratorio.*;



public class ExamenLaboratorio extends ServicioMedico {
    private String indicacionesPreparacion; // ej. "Ayuno de 8 horas", "Muestra de primera orina"
    private LaboratorioExterno laboratorioConvenio;

    public ExamenLaboratorio(){super();};

    public ExamenLaboratorio(int idServicio, String codigo, String nombre, double precioBase, String indicacionesPreparacion,
                             LaboratorioExterno laboratorioConvenio) {
        super(idServicio, codigo, nombre, precioBase, TipoServicio.EXAMEN_LABORATORIO);
        this.indicacionesPreparacion = indicacionesPreparacion != null ? indicacionesPreparacion : "Sin indicaciones especiales";
        this.laboratorioConvenio = laboratorioConvenio;
    }


    public String getIndicacionesPreparacion() {
        return indicacionesPreparacion;
    }

    public void setIndicacionesPreparacion(String indicacionesPreparacion) {
        this.indicacionesPreparacion = indicacionesPreparacion;
    }

    public LaboratorioExterno getLaboratorioConvenio() {
        return laboratorioConvenio;
    }

    public void setLaboratorioConvenio(LaboratorioExterno laboratorioConvenio) {
        this.laboratorioConvenio = laboratorioConvenio;
    }
}
