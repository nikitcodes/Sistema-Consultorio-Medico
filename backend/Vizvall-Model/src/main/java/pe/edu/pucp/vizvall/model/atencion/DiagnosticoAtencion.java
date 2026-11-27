package pe.edu.pucp.vizvall.model.atencion;

public class DiagnosticoAtencion {
    private int idDiagnosticoAtencion;
    private AtencionMedica atencion;
    private DiagnosticoCie10 diagnostico;
    private String observaciones;

    public DiagnosticoAtencion() {
    }

    public DiagnosticoAtencion(int idDiagnosticoAtencion, AtencionMedica atencion, DiagnosticoCie10 diagnostico, String observaciones) {
        this.idDiagnosticoAtencion = idDiagnosticoAtencion;
        this.atencion = atencion;
        this.diagnostico = diagnostico;
        this.observaciones = observaciones;
    }

    public int getIdDiagnosticoAtencion() {
        return idDiagnosticoAtencion;
    }

    public void setIdDiagnosticoAtencion(int idDiagnosticoAtencion) {
        this.idDiagnosticoAtencion = idDiagnosticoAtencion;
    }

    public AtencionMedica getAtencion() {
        return atencion;
    }

    public void setAtencion(AtencionMedica atencion) {
        this.atencion = atencion;
    }

    public DiagnosticoCie10 getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(DiagnosticoCie10 diagnostico) {
        this.diagnostico = diagnostico;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
