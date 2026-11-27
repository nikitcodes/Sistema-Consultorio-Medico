package pe.edu.pucp.vizvall.model.pago;

import pe.edu.pucp.vizvall.model.enums.MetodoPago;


public class InfoPagoClinica {
    private int id;
    private MetodoPago metodoPago;
    private String titular;
    private String numeroOCuenta;
    private String banco;
    private String instrucciones;
    private String politicaDevolucion;
    private boolean activo;

    public InfoPagoClinica() {
        this.activo = true;
    }

    public InfoPagoClinica(int id, MetodoPago metodoPago, String titular, String numeroOCuenta,
                            String banco, String instrucciones, String politicaDevolucion, boolean activo) {
        this.id = id;
        this.metodoPago = metodoPago;
        this.titular = titular;
        this.numeroOCuenta = numeroOCuenta;
        this.banco = banco;
        this.instrucciones = instrucciones;
        this.politicaDevolucion = politicaDevolucion;
        this.activo = activo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getTitular() {
        return titular;
    }

    public void setTitular(String titular) {
        this.titular = titular;
    }

    public String getNumeroOCuenta() {
        return numeroOCuenta;
    }

    public void setNumeroOCuenta(String numeroOCuenta) {
        this.numeroOCuenta = numeroOCuenta;
    }

    public String getBanco() {
        return banco;
    }

    public void setBanco(String banco) {
        this.banco = banco;
    }

    public String getInstrucciones() {
        return instrucciones;
    }

    public void setInstrucciones(String instrucciones) {
        this.instrucciones = instrucciones;
    }

    public String getPoliticaDevolucion() {
        return politicaDevolucion;
    }

    public void setPoliticaDevolucion(String politicaDevolucion) {
        this.politicaDevolucion = politicaDevolucion;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
