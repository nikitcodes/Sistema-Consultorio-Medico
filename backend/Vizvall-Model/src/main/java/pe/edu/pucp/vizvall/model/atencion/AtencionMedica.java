
package pe.edu.pucp.vizvall.model.atencion;

//pe.pucp.progra3.vizvall.model
import pe.edu.pucp.vizvall.model.laboratorio.*;


import java.time.LocalDateTime;
import java.util.ArrayList;

import java.util.List;


public class AtencionMedica {
    private int idAtencion;
    private CitaMedica citaAsociada;
    private Triaje triaje;
    private String analisis;
    private HistoriaClinica historiaClinica;

    private List<DiagnosticoCie10> diagnosticos;

    private String indicaciones;

    private  List<Receta> recetas;

    private LocalDateTime fechaHora;

    private boolean completada;

    public AtencionMedica(int idAtencion, CitaMedica citaAsociada, Triaje triaje, String analisis) {
        this.idAtencion = idAtencion;
        this.citaAsociada = citaAsociada;
        this.triaje = triaje;
        this.analisis = analisis != null ? analisis : "Sin motivo detallado";
        this.recetas = new ArrayList<>();

        this.fechaHora = LocalDateTime.now();
        this.completada = false;
        this.diagnosticos=new ArrayList<>();
    }

    public AtencionMedica(){
        this.recetas=new ArrayList<>();
        this.diagnosticos=new ArrayList<>();
    };








    public HistoriaClinica getHistoriaClinica() {
        return historiaClinica;
    }

    public void setHistoriaClinica(HistoriaClinica historiaClinica) {
        this.historiaClinica = historiaClinica;
    }

    public boolean isCompletada() {
        return completada;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public List<Receta> getRecetas() {
        return recetas;
    }

    public void setRecetas(List<Receta> recetas) {
        this.recetas = recetas;
    }

    public String getIndicaciones() {
        return indicaciones;
    }

    public void setIndicaciones(String indicaciones) {
        this.indicaciones = indicaciones;
    }


    public String getAnalisis() {
        return analisis;
    }

    public void setAnalisis(String analisis) {
        this.analisis = analisis;
    }

    public Triaje getTriaje() {
        return triaje;
    }

    public void setTriaje(Triaje triaje) {
        this.triaje = triaje;
    }

    public CitaMedica getCitaAsociada() {
        return citaAsociada;
    }

    public void setCitaAsociada(CitaMedica citaAsociada) {
        this.citaAsociada = citaAsociada;
    }

    public int getIdAtencion() {
        return idAtencion;
    }

    public void setIdAtencion(int idAtencion) {
        this.idAtencion = idAtencion;
    }

    public List<DiagnosticoCie10> getDiagnosticos() {
        return diagnosticos;
    }

    public void setDiagnosticos(List<DiagnosticoCie10> diagnosticos) {
        this.diagnosticos = diagnosticos;
    }


    public void setCompletada(boolean completada) {
        this.completada = completada;
    }



}
