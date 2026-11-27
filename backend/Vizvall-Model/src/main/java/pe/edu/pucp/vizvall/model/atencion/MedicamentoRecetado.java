package pe.edu.pucp.vizvall.model.atencion;


public class MedicamentoRecetado {
    private Medicamento medicamento;
    private String dosis;
    private String duracionTratamiento;

    public MedicamentoRecetado(){}

    public MedicamentoRecetado(Medicamento medicamento, String dosis, String duracionTratamiento) {
        this.medicamento = medicamento;
        this.dosis = dosis;
        this.duracionTratamiento = duracionTratamiento != null ? duracionTratamiento : "Segun indicaciones";
    }

    public Medicamento getMedicamento() {
        return medicamento;
    }

    public void setMedicamento(Medicamento medicamento) {
        this.medicamento = medicamento;
    }

    public String getDosis() {
        return dosis;
    }

    public void setDosis(String dosis) {
        this.dosis = dosis;
    }

    public String getDuracionTratamiento() {
        return duracionTratamiento;
    }

    public void setDuracionTratamiento(String duracionTratamiento) {
        this.duracionTratamiento = duracionTratamiento;
    }


}
