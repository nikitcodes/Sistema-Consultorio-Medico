package pe.edu.pucp.vizvall.model.atencion;

public class Medicamento {
    private int idMedicamento;
    private String nombreMedicamento;
    private String presentacion;// jarabe, ampolla, etc
    private String concentracion;


    public Medicamento(){}

    public Medicamento(int idMedicamento, String nombreMedicamento, String presentacion, String concentracion) {
        this.idMedicamento = idMedicamento;
        this.nombreMedicamento = nombreMedicamento;
        this.presentacion = presentacion != null ? presentacion : "Estándar";
        this.concentracion = concentracion;
    }

    public int getIdMedicamento() {
        return idMedicamento;
    }

    public void setIdMedicamento(int idMedicamento) {
        this.idMedicamento = idMedicamento;
    }

    public String getNombreMedicamento() {
        return nombreMedicamento;
    }

    public void setNombreMedicamento(String nombreMedicamento) {
        this.nombreMedicamento = nombreMedicamento;
    }

    public String getPresentacion() {
        return presentacion;
    }

    public void setPresentacion(String presentacion) {
        this.presentacion = presentacion;
    }

    public String getConcentracion() {
        return concentracion;
    }

    public void setConcentracion(String concentracion) {
        this.concentracion = concentracion;
    }
}
