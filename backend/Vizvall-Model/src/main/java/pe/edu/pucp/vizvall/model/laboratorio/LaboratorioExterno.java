
package pe.edu.pucp.vizvall.model.laboratorio;


public class LaboratorioExterno {
    private int ID;
    private String RUC;
    private String razonSocial;
    private String direccion;
    private String telefono;
    private boolean esProveedorExclusivo;

    public LaboratorioExterno(){};

    public LaboratorioExterno(String RUC, String razonSocial, String direccion, String telefono) {
        this.RUC = RUC;
        this.razonSocial = razonSocial;
        this.direccion = direccion;
        this.telefono = telefono;
        this.esProveedorExclusivo = true;
    }

    public String getRUC() {
        return RUC;
    }

    public void setRUC(String RUC) {
        this.RUC = RUC;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public boolean getEsProveedorExclusivo() {
        return esProveedorExclusivo;
    }

    public void setEsProveedorExclusivo(boolean esProveedorExclusivo) {
        this.esProveedorExclusivo = esProveedorExclusivo;
    }

    public int getID() {
        return ID;
    }

    public void setID(int ID) {
        this.ID = ID;
    }


}
