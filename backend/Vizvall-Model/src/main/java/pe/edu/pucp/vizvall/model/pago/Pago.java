package pe.edu.pucp.vizvall.model.pago;

import pe.edu.pucp.vizvall.model.enums.*;

import java.time.LocalDateTime;


public class Pago {
    private int idPago;
    private String codigoTransaccion;
    private double montoTotal;
    private double montoReserva;
    private double montoDescuento;
    private MetodoPago metodoPago;
    private EstadoPago estadoPago;
    private String referenciaOperacion;
    private LocalDateTime fechaPago;


    private String comprobanteHash;
    private String comprobanteUrl;
    private RazonCasoPago razonCaso = RazonCasoPago.NINGUNO;
    private LocalDateTime fechaLimiteVerificacion;
    private Integer adminRevisorId;
    private LocalDateTime fechaRevision;
    private String notaRevision;
    private double montoReembolsado;
    private LocalDateTime fechaReembolso;

    public Pago() {
        this.estadoPago = EstadoPago.PENDIENTE;
        this.razonCaso = RazonCasoPago.NINGUNO;
        this.fechaPago = LocalDateTime.now();
    }

    public Pago(int idPago, String codigoTransaccion, double montoTotal) {
        this.idPago = idPago;
        this.codigoTransaccion = codigoTransaccion;
        this.montoTotal = montoTotal;
        this.montoReserva = 0.0;
        this.montoDescuento = 0.0;
        this.estadoPago = EstadoPago.PENDIENTE;
        this.razonCaso = RazonCasoPago.NINGUNO;
        this.fechaPago = LocalDateTime.now();
    }

    public void registrarReserva(double monto, MetodoPago metodo, String refOperacion) {
        this.montoReserva = monto;
        this.metodoPago = metodo;
        this.referenciaOperacion = refOperacion;
        this.fechaPago = LocalDateTime.now();
        if (monto > 0 && monto < montoTotal) {
            this.estadoPago = EstadoPago.ADELANTO_PAGADO;
        } else if (this.montoReserva == montoTotal) {
            this.estadoPago = EstadoPago.PAGADO_TOTAL;
        }
    }

    public void registrarEvidencia(String refOperacion, String urlComprobante, String hashComprobante) {
        this.referenciaOperacion = refOperacion;
        this.comprobanteUrl = urlComprobante;
        this.comprobanteHash = hashComprobante;
        this.estadoPago = EstadoPago.EN_VERIFICACION;
        this.razonCaso = RazonCasoPago.NINGUNO;
    }

    public int getIdPago() {
        return idPago;
    }

    public void setIdPago(int idPago) {
        this.idPago = idPago;
    }

    public String getCodigoTransaccion() {
        return codigoTransaccion;
    }

    public void setCodigoTransaccion(String codigoTransaccion) {
        this.codigoTransaccion = codigoTransaccion;
    }

    public double getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(double montoTotal) {
        this.montoTotal = montoTotal;
    }

    public double getMontoReserva() {
        return montoReserva;
    }

    public void setMontoReserva(double montoReserva) {
        this.montoReserva = montoReserva;
    }

    public double getMontoDescuento() {
        return montoDescuento;
    }

    public void setMontoDescuento(double montoDescuento) {
        this.montoDescuento = montoDescuento;
    }

    public MetodoPago getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = metodoPago;
    }

    public EstadoPago getEstadoPago() {
        return estadoPago;
    }

    public void setEstadoPago(EstadoPago estadoPago) {
        this.estadoPago = estadoPago;
    }

    public String getReferenciaOperacion() {
        return referenciaOperacion;
    }

    public void setReferenciaOperacion(String referenciaOperacion) {
        this.referenciaOperacion = referenciaOperacion;
    }

    public LocalDateTime getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDateTime fechaPago) {
        this.fechaPago = fechaPago;
    }

    public String getComprobanteHash() {
        return comprobanteHash;
    }

    public void setComprobanteHash(String comprobanteHash) {
        this.comprobanteHash = comprobanteHash;
    }

    public String getComprobanteUrl() {
        return comprobanteUrl;
    }

    public void setComprobanteUrl(String comprobanteUrl) {
        this.comprobanteUrl = comprobanteUrl;
    }

    public RazonCasoPago getRazonCaso() {
        return razonCaso;
    }

    public void setRazonCaso(RazonCasoPago razonCaso) {
        this.razonCaso = razonCaso;
    }

    public LocalDateTime getFechaLimiteVerificacion() {
        return fechaLimiteVerificacion;
    }

    public void setFechaLimiteVerificacion(LocalDateTime fechaLimiteVerificacion) {
        this.fechaLimiteVerificacion = fechaLimiteVerificacion;
    }

    public Integer getAdminRevisorId() {
        return adminRevisorId;
    }

    public void setAdminRevisorId(Integer adminRevisorId) {
        this.adminRevisorId = adminRevisorId;
    }

    public LocalDateTime getFechaRevision() {
        return fechaRevision;
    }

    public void setFechaRevision(LocalDateTime fechaRevision) {
        this.fechaRevision = fechaRevision;
    }

    public String getNotaRevision() {
        return notaRevision;
    }

    public void setNotaRevision(String notaRevision) {
        this.notaRevision = notaRevision;
    }

    public double getMontoReembolsado() {
        return montoReembolsado;
    }

    public void setMontoReembolsado(double montoReembolsado) {
        this.montoReembolsado = montoReembolsado;
    }

    public LocalDateTime getFechaReembolso() {
        return fechaReembolso;
    }

    public void setFechaReembolso(LocalDateTime fechaReembolso) {
        this.fechaReembolso = fechaReembolso;
    }
}
