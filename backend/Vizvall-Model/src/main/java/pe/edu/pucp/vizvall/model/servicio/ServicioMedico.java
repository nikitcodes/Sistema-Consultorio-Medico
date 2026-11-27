package pe.edu.pucp.vizvall.model.servicio;

import pe.edu.pucp.vizvall.model.enums.*;



public abstract class ServicioMedico  {
    private int idServicio;
    private String codigo;
    private String nombre;
    private double precioBase;
    private TipoServicio tipoServicio;

    public ServicioMedico(){};

    public ServicioMedico(int idServicio, String codigo, String nombre, double precioBase, TipoServicio tipoServicio) {

        this.idServicio = idServicio;
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioBase = precioBase;
        this.tipoServicio = tipoServicio;
    }

    public int getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(int idServicio) {
        this.idServicio = idServicio;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    public TipoServicio getTipoServicio() {
        return tipoServicio;
    }

    public void setTipoServicio(TipoServicio tipoServicio) {
        this.tipoServicio = tipoServicio;
    }

}
