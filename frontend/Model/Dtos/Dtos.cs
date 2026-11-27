using System;
using System.Collections.Generic;
using Newtonsoft.Json;

namespace Model.Dtos;

public class PersonaDto
{
    [JsonProperty("id")]
    public int Id { get; set; }

    [JsonProperty("dni")]
    public string Dni { get; set; } = string.Empty;

    [JsonProperty("nombres")]
    public string Nombres { get; set; } = string.Empty;

    [JsonProperty("apellidos")]
    public string Apellidos { get; set; } = string.Empty;

    [JsonProperty("telefono")]
    public string Telefono { get; set; } = string.Empty;

    [JsonProperty("correo")]
    public string Correo { get; set; } = string.Empty;

    [JsonProperty("fechaNacimiento")]
    public string? FechaNacimiento { get; set; }

    [JsonProperty("tipoPersona")]
    public string? TipoPersona { get; set; }

    [JsonIgnore]
    public string NombreCompleto => $"{Nombres} {Apellidos}".Trim();
}

public class PacienteDto : PersonaDto
{
    [JsonProperty("contactoEmergencia")]
    public string ContactoEmergencia { get; set; } = string.Empty;
}

public class EmpleadoDto : PersonaDto
{
    [JsonProperty("codigoEmpleado")]
    public string? CodigoEmpleado { get; set; }

    [JsonProperty("sueldoBase")]
    public double SueldoBase { get; set; }

    [JsonProperty("fechaIngreso")]
    public string? FechaIngreso { get; set; }
}

public class MedicoDto : EmpleadoDto
{
    [JsonProperty("cmp")]
    public string Cmp { get; set; } = string.Empty;

    [JsonProperty("especialidad")]
    public string? Especialidad { get; set; }
}

public class MedicoGeneralDto : MedicoDto
{
    [JsonProperty("bonoPorEcografia")]
    public double BonoPorEcografia { get; set; }

    [JsonProperty("cantidadEcografiasMes")]
    public int CantidadEcografiasMes { get; set; }
}

public class MedicoEspecialistaDto : MedicoDto
{
    [JsonProperty("esFreelance")]
    public bool EsFreelance { get; set; }

    [JsonProperty("porcentajeHonorario")]
    public double PorcentajeHonorario { get; set; }

    [JsonProperty("honorariosAcumuladosMes")]
    public double HonorariosAcumuladosMes { get; set; }
}

public class PersonalEnfermeriaDto : EmpleadoDto
{
    [JsonProperty("colegiaturaCEP")]
    public string ColegiaturaCep { get; set; } = string.Empty;

    [JsonProperty("turnoAsignado")]
    public string TurnoAsignado { get; set; } = string.Empty;
}

public class PersonalAdministrativoDto : EmpleadoDto
{
    [JsonProperty("cargo")]
    public string? Cargo { get; set; }

    [JsonProperty("bonificacionGestion")]
    public double BonificacionGestion { get; set; }
}

public class LaboratorioExternoDto
{
    [JsonProperty("ID")]
    public int Id { get; set; }

    [JsonProperty("id")]
    public int IdAlt { set => Id = value; }

    [JsonProperty("RUC")]
    public string Ruc { get; set; } = string.Empty;

    [JsonProperty("ruc")]
    public string RucAlt { set => Ruc = value; }

    [JsonProperty("razonSocial")]
    public string RazonSocial { get; set; } = string.Empty;

    [JsonProperty("direccion")]
    public string Direccion { get; set; } = string.Empty;

    [JsonProperty("telefono")]
    public string Telefono { get; set; } = string.Empty;

    [JsonProperty("esProveedorExclusivo")]
    public bool EsProveedorExclusivo { get; set; }
}

public class ServicioMedicoDto
{
    [JsonProperty("idServicio")]
    public int IdServicio { get; set; }

    [JsonProperty("codigo")]
    public string Codigo { get; set; } = string.Empty;

    [JsonProperty("nombre")]
    public string Nombre { get; set; } = string.Empty;

    [JsonProperty("precioBase")]
    public double PrecioBase { get; set; }

    [JsonProperty("tipoServicio")]
    public string? TipoServicio { get; set; }
}

public class ConsultaMedicaDto : ServicioMedicoDto
{
    [JsonProperty("especialidad")]
    public string? Especialidad { get; set; }

    [JsonProperty("medicoAsignado")]
    public MedicoDto? MedicoAsignado { get; set; }

    [JsonProperty("porcentajeRetencionCentro")]
    public double PorcentajeRetencionCentro { get; set; }
}

public class ExamenLaboratorioDto : ServicioMedicoDto
{
    [JsonProperty("indicacionesPreparacion")]
    public string IndicacionesPreparacion { get; set; } = string.Empty;

    [JsonProperty("laboratorioConvenio")]
    public LaboratorioExternoDto? LaboratorioConvenio { get; set; }
}

public class ProcedimientoCardiovascularDto : ServicioMedicoDto
{
    [JsonProperty("tipoCuracion")]
    public string TipoCuracion { get; set; } = string.Empty;

    [JsonProperty("costoInsumosEspeciales")]
    public double CostoInsumosEspeciales { get; set; }

    [JsonProperty("honorarioCirujano")]
    public double HonorarioCirujano { get; set; }

    [JsonProperty("cirujanoResponsable")]
    public MedicoEspecialistaDto? CirujanoResponsable { get; set; }

    [JsonProperty("paciente")]
    public string? Paciente { get; set; }

    [JsonProperty("insumos")]
    public string? Insumos { get; set; }

    [JsonProperty("fechaRegistro")]
    public string? FechaRegistro { get; set; }

    [JsonIgnore]
    public double Honorario
    {
        get => HonorarioCirujano > 0 ? HonorarioCirujano : PrecioBase;
        set
        {
            HonorarioCirujano = value;
            PrecioBase = value;
        }
    }

    [JsonIgnore]
    public DateTime FechaRegistroParsed => DateTime.TryParse(FechaRegistro, out var d) ? d : DateTime.Today;
}

public class ProcedimientoEcografiaDto : ServicioMedicoDto
{
    [JsonProperty("regionAnatomica")]
    public string RegionAnatomica { get; set; } = string.Empty;

    [JsonProperty("costoInsumosEcografo")]
    public double CostoInsumosEcografo { get; set; }

    [JsonProperty("bonificacionMedico")]
    public double BonificacionMedico { get; set; }

    [JsonProperty("medicoOperador")]
    public MedicoGeneralDto? MedicoOperador { get; set; }

    [JsonProperty("pacienteNombre")]
    public string? PacienteNombre { get; set; }

    [JsonProperty("hallazgos")]
    public string? Hallazgos { get; set; }

    [JsonProperty("fechaRegistro")]
    public string? FechaRegistro { get; set; }

    [JsonIgnore]
    public DateTime FechaRegistroParsed => DateTime.TryParse(FechaRegistro, out var d) ? d : DateTime.Today;
}

public class MedicamentoDto
{
    [JsonProperty("idMedicamento")]
    public int IdMedicamento { get; set; }

    [JsonProperty("nombreMedicamento")]
    public string NombreMedicamento { get; set; } = string.Empty;

    [JsonProperty("presentacion")]
    public string Presentacion { get; set; } = string.Empty;

    [JsonProperty("concentracion")]
    public string Concentracion { get; set; } = string.Empty;
}

public class DiagnosticoCie10Dto
{
    [JsonProperty("id")]
    public int Id { get; set; }

    [JsonProperty("codigo")]
    public string Codigo { get; set; } = string.Empty;

    [JsonProperty("descripcion")]
    public string Descripcion { get; set; } = string.Empty;

    [JsonProperty("categoria")]
    public string Categoria { get; set; } = string.Empty;
}

public class HorarioDisponibilidadDto
{
    [JsonProperty("idHorario")]
    public int IdHorario { get; set; }

    [JsonProperty("fecha")]
    public string? Fecha { get; set; }

    [JsonProperty("horaInicio")]
    public string? HoraInicio { get; set; }

    [JsonProperty("horaFin")]
    public string? HoraFin { get; set; }

    [JsonProperty("estaReservado")]
    public bool EstaReservado { get; set; }

    [JsonProperty("medico")]
    public MedicoDto? Medico { get; set; }

    [JsonIgnore]
    public TimeOnly Inicio => TimeOnly.TryParse(HoraInicio, out var t) ? t : default;

    [JsonIgnore]
    public TimeOnly Fin => TimeOnly.TryParse(HoraFin, out var t) ? t : default;

    [JsonIgnore]
    public DateOnly FechaParsed => DateOnly.TryParse(Fecha, out var d) ? d : default;
}

public class PagoDto
{
    [JsonProperty("idPago")]
    public int IdPago { get; set; }

    [JsonProperty("codigoTransaccion")]
    public string CodigoTransaccion { get; set; } = string.Empty;

    [JsonProperty("montoTotal")]
    public double MontoTotal { get; set; }

    [JsonProperty("montoReserva")]
    public double MontoReserva { get; set; }

    [JsonProperty("montoDescuento")]
    public double MontoDescuento { get; set; }

    [JsonProperty("metodoPago")]
    public string? MetodoPago { get; set; }

    [JsonProperty("estadoPago")]
    public string? EstadoPago { get; set; }

    [JsonProperty("referenciaOperacion")]
    public string? ReferenciaOperacion { get; set; }

    [JsonProperty("fechaPago")]
    public string? FechaPago { get; set; }
    [JsonProperty("comprobanteUrl")]
    public string? ComprobanteUrl { get; set; }

    [JsonProperty("comprobanteHash")]
    public string? ComprobanteHash { get; set; }

    [JsonProperty("razonCaso")]
    public string? RazonCaso { get; set; }

    [JsonProperty("fechaLimiteVerificacion")]
    public string? FechaLimiteVerificacion { get; set; }

    [JsonProperty("adminRevisorId")]
    public int? AdminRevisorId { get; set; }

    [JsonProperty("fechaRevision")]
    public string? FechaRevision { get; set; }

    [JsonProperty("notaRevision")]
    public string? NotaRevision { get; set; }

    [JsonProperty("montoReembolsado")]
    public double MontoReembolsado { get; set; }

    [JsonProperty("fechaReembolso")]
    public string? FechaReembolso { get; set; }

}

public class CitaMedicaDto
{
    [JsonProperty("idCita")]
    public int IdCita { get; set; }

    [JsonProperty("codigoCita")]
    public string CodigoCita { get; set; } = string.Empty;

    [JsonProperty("paciente")]
    public PacienteDto? Paciente { get; set; }

    [JsonProperty("medico")]
    public MedicoDto? Medico { get; set; }

    [JsonProperty("servicioMedico")]
    public ServicioMedicoDto? ServicioMedico { get; set; }

    [JsonProperty("fechaCita")]
    public string? FechaCita { get; set; }

    [JsonProperty("horaCita")]
    public string? HoraCita { get; set; }

    [JsonProperty("estadoCita")]
    public string? EstadoCita { get; set; }

    [JsonProperty("pago")]
    public PagoDto? Pago { get; set; }

    [JsonProperty("observaciones")]
    public string? Observaciones { get; set; }

    [JsonIgnore]
    public int? IdAtencion { get; set; }

    [JsonIgnore]
    public DateTime Fecha => DateTime.TryParse(FechaCita, out var d) ? d : DateTime.Today;

    [JsonIgnore]
    public string? Estado => EstadoCita;
}

public class TriajeDto
{
    [JsonProperty("idTriaje")]
    public int IdTriaje { get; set; }

    [JsonProperty("id")]
    public int IdAlt { set => IdTriaje = value; }

    [JsonProperty("pesoKg")]
    public double PesoKg { get; set; }

    [JsonProperty("tallaMetros")]
    public double TallaMetros { get; set; }

    [JsonProperty("presionArterial")]
    public string PresionArterial { get; set; } = string.Empty;

    [JsonProperty("temperaturaCelsius")]
    public double TemperaturaCelsius { get; set; }

    [JsonProperty("frecuenciaCardiacaLpm")]
    public int FrecuenciaCardiacaLpm { get; set; }

    [JsonProperty("fechaHora")]
    public string? FechaHora { get; set; }

    [JsonProperty("enfermeroResponsable")]
    public PersonalEnfermeriaDto? EnfermeroResponsable { get; set; }

    [JsonProperty("paciente")]
    public PacienteDto? Paciente { get; set; }

    [JsonProperty("saturacionOxigeno")]
    public int? SaturacionOxigeno { get; set; }

    [JsonProperty("derivacion")]
    public string? Derivacion { get; set; }

    [JsonIgnore]
    public double Imc => (TallaMetros > 0) ? Math.Round(PesoKg / (TallaMetros * TallaMetros), 1) : 0;
}

public class MedicamentoRecetadoDto
{
    [JsonProperty("medicamento")]
    public MedicamentoDto? Medicamento { get; set; }

    [JsonProperty("dosis")]
    public string Dosis { get; set; } = string.Empty;

    [JsonProperty("duracionTratamiento")]
    public string DuracionTratamiento { get; set; } = string.Empty;

    [JsonIgnore]
    public string Duracion
    {
        get => DuracionTratamiento;
        set => DuracionTratamiento = value;
    }
}

public class DetalleRecetaDto : MedicamentoRecetadoDto
{
}

public class RecetaDto
{
    [JsonProperty("idReceta")]
    public int IdReceta { get; set; }

    [JsonProperty("fechaEmision")]
    public string? FechaEmision { get; set; }

    [JsonProperty("receta")]
    public List<MedicamentoRecetadoDto> Receta { get; set; } = new();

    [JsonProperty("atencion")]
    public AtencionMedicaDto? Atencion { get; set; }

    [JsonProperty("paciente")]
    public PacienteDto? Paciente { get; set; }

    [JsonProperty("medico")]
    public MedicoDto? Medico { get; set; }
}

public class AtencionMedicaDto
{
    [JsonProperty("idAtencion")]
    public int IdAtencion { get; set; }

    [JsonProperty("citaAsociada")]
    public CitaMedicaDto? CitaAsociada { get; set; }

    [JsonProperty("triaje")]
    public TriajeDto? Triaje { get; set; }

    [JsonProperty("analisis")]
    public string Analisis { get; set; } = string.Empty;

    [JsonProperty("historiaClinica")]
    public HistoriaClinicaDto? HistoriaClinica { get; set; }

    [JsonProperty("diagnosticos")]
    public List<DiagnosticoCie10Dto> Diagnosticos { get; set; } = new();

    [JsonProperty("indicaciones")]
    public string Indicaciones { get; set; } = string.Empty;

    [JsonProperty("recetas")]
    public List<RecetaDto> Recetas { get; set; } = new();

    [JsonProperty("fechaHora")]
    public string? FechaHora { get; set; }

    [JsonProperty("completada")]
    public bool Completada { get; set; }

    [JsonIgnore]
    public DateTime FechaHoraParsed => DateTime.TryParse(FechaHora, out var d) ? d : DateTime.Now;

    [JsonIgnore]
    public MedicoDto? Medico => CitaAsociada?.Medico;
}

public class HistoriaClinicaDto
{
    [JsonProperty("idHistoriaClinica")]
    public int IdHistoriaClinica { get; set; }

    [JsonProperty("paciente")]
    public PacienteDto? Paciente { get; set; }

    [JsonProperty("fechaApertura")]
    public string? FechaApertura { get; set; }

    [JsonProperty("antecedente")]
    public string? Antecedente { get; set; }

    [JsonProperty("atenciones")]
    public List<AtencionMedicaDto> Atenciones { get; set; } = new();

    [JsonIgnore]
    public DateTime FechaAperturaParsed => DateTime.TryParse(FechaApertura, out var d) ? d : DateTime.Today;

    [JsonIgnore]
    public string? AntecedenteMedico
    {
        get => Antecedente;
        set => Antecedente = value;
    }
}

public class ItemReporteVentaDto
{
    [JsonProperty("codigoTransaccion")]
    public string CodigoTransaccion { get; set; } = string.Empty;

    [JsonProperty("nombreServicio")]
    public string NombreServicio { get; set; } = string.Empty;

    [JsonProperty("tipoServicio")]
    public string TipoServicio { get; set; } = string.Empty;

    [JsonProperty("especialidad")]
    public string Especialidad { get; set; } = string.Empty;

    [JsonProperty("montoFacturado")]
    public double MontoFacturado { get; set; }

    [JsonProperty("gananciaCentroMedico")]
    public double GananciaCentroMedico { get; set; }

    [JsonProperty("costoOperativoOPagoMedico")]
    public double CostoOperativoOPagoMedico { get; set; }

    [JsonProperty("fecha")]
    public string? Fecha { get; set; }

    [JsonIgnore]
    public double MargenPorcentual => (MontoFacturado > 0) ? Math.Round((GananciaCentroMedico / MontoFacturado) * 100, 1) : 0;
}

public class ReporteFinancieroDto
{
    [JsonProperty("titulo")]
    public string Titulo { get; set; } = string.Empty;

    [JsonProperty("fechaInicio")]
    public string FechaInicio { get; set; } = string.Empty;

    [JsonProperty("fechaFin")]
    public string FechaFin { get; set; } = string.Empty;

    [JsonProperty("ventasTotales")]
    public double VentasTotales { get; set; }

    [JsonProperty("gananciaNeta")]
    public double GananciaNeta { get; set; }

    [JsonProperty("cumplimientoMetaDiaria")]
    public double CumplimientoMetaDiaria { get; set; }

    [JsonProperty("ventasPorEspecialidad")]
    public Dictionary<string, double> VentasPorEspecialidad { get; set; } = new();

    [JsonProperty("gananciaPorTipoServicio")]
    public Dictionary<string, double> GananciaPorTipoServicio { get; set; } = new();

    [JsonProperty("resumenEjecutivo")]
    public string ResumenEjecutivo { get; set; } = string.Empty;

    [JsonProperty("items")]
    public List<ItemReporteVentaDto> Items { get; set; } = new();

    [JsonProperty("totalTransacciones")]
    public int TotalTransacciones
    {
        get => _totalTransacciones > 0 ? _totalTransacciones : (Items?.Count ?? 0);
        set => _totalTransacciones = value;
    }
    private int _totalTransacciones;
}

public class OrdenLaboratorioDto
{
    [JsonProperty("idOrden")]
    public int IdOrden { get; set; }

    [JsonProperty("id")]
    public int IdAlt { set => IdOrden = value; }

    [JsonProperty("codigoOrden")]
    public string CodigoOrden { get; set; } = string.Empty;

    [JsonProperty("paciente")]
    public PacienteDto? Paciente { get; set; }

    [JsonProperty("medicoSolicitante")]
    public MedicoDto? MedicoSolicitante { get; set; }

    [JsonProperty("examen")]
    public ExamenLaboratorioDto? Examen { get; set; }

    [JsonProperty("estadoMuestra")]
    public string? EstadoMuestra { get; set; }

    [JsonProperty("rutaPdfResultado")]
    public string? RutaPdfResultado { get; set; }

    [JsonProperty("fechaTomaMuestra")]
    public string? FechaTomaMuestra { get; set; }

    [JsonProperty("fechaResultado")]
    public string? FechaResultado { get; set; }

    [JsonProperty("entregadoImpreso")]
    public bool EntregadoImpreso { get; set; }

    [JsonProperty("atencionMedica")]
    public AtencionMedicaDto? AtencionMedica { get; set; }
}

public class ReservaCitaInputDto
{
    [JsonProperty("idPaciente")]
    public int IdPaciente { get; set; }

    [JsonProperty("idHorario")]
    public int IdHorario { get; set; }

    [JsonProperty("metodoPago")]
    public string MetodoPago { get; set; } = "YAPE";

    [JsonProperty("referenciaOperacion")]
    public string ReferenciaOperacion { get; set; } = string.Empty;

    [JsonProperty("montoPagado")]
    public double MontoPagado { get; set; }
}



public class SesionUsuarioDto
{
    [JsonProperty("personaId")]
    public int PersonaId { get; set; }

    [JsonProperty("tipoPersona")]
    public string TipoPersona { get; set; } = string.Empty;

    [JsonProperty("rol")]
    public string Rol { get; set; } = string.Empty;

    [JsonProperty("dni")]
    public string Dni { get; set; } = string.Empty;

    [JsonProperty("nombres")]
    public string Nombres { get; set; } = string.Empty;

    [JsonProperty("apellidos")]
    public string Apellidos { get; set; } = string.Empty;

    [JsonProperty("correo")]
    public string Correo { get; set; } = string.Empty;

    [JsonProperty("contrasenaEsDni")]
    public bool ContrasenaEsDni { get; set; }

    [JsonIgnore]
    public string NombreCompleto => $"{Nombres} {Apellidos}".Trim();
}

public class LoginRequestDto
{
    [JsonProperty("usuario")]
    public string Usuario { get; set; } = string.Empty;

    [JsonProperty("contrasena")]
    public string Contrasena { get; set; } = string.Empty;
}

public class RegistroPacienteRequestDto
{
    [JsonProperty("dni")] public string Dni { get; set; } = string.Empty;
    [JsonProperty("nombres")] public string Nombres { get; set; } = string.Empty;
    [JsonProperty("apellidos")] public string Apellidos { get; set; } = string.Empty;
    [JsonProperty("telefono")] public string Telefono { get; set; } = string.Empty;
    [JsonProperty("correo")] public string Correo { get; set; } = string.Empty;
    [JsonProperty("fechaNacimiento")] public string FechaNacimiento { get; set; } = string.Empty; // yyyy-MM-dd
    [JsonProperty("contactoEmergencia")] public string ContactoEmergencia { get; set; } = string.Empty;
}

public class CambioContrasenaDto
{
    [JsonProperty("contrasenaActual")] public string? ContrasenaActual { get; set; }
    [JsonProperty("contrasenaNueva")] public string ContrasenaNueva { get; set; } = string.Empty;
}



public class SolicitudGeneracionDto
{
    [JsonProperty("idMedico")]
    public int IdMedico { get; set; }

    [JsonProperty("fechaDesde")]
    public string FechaDesde { get; set; } = string.Empty;

    [JsonProperty("fechaHasta")]
    public string FechaHasta { get; set; } = string.Empty;

    [JsonProperty("diasSemana")]
    public List<string> DiasSemana { get; set; } = new();

    [JsonProperty("horaInicio")]
    public string HoraInicio { get; set; } = string.Empty;

    [JsonProperty("horaFin")]
    public string HoraFin { get; set; } = string.Empty;

    [JsonProperty("minutosPorCita")]
    public int MinutosPorCita { get; set; }

    [JsonProperty("franjasLibres")]
    public List<string> FranjasLibres { get; set; } = new();
}

public class TramoDto
{
    [JsonProperty("inicio")]
    public string Inicio { get; set; } = string.Empty;

    [JsonProperty("fin")]
    public string Fin { get; set; } = string.Empty;
}

public class FranjasDiaDto
{
    [JsonProperty("franjas")]
    public List<TramoDto> Franjas { get; set; } = new();

    [JsonProperty("descansos")]
    public List<TramoDto> Descansos { get; set; } = new();
}

public class VistaPreviaDto
{
    [JsonProperty("fechas")]
    public List<string> Fechas { get; set; } = new();

    [JsonProperty("resultado")]
    public FranjasDiaDto? Resultado { get; set; }

    [JsonProperty("totalFranjas")]
    public int TotalFranjas { get; set; }
}

public class GenerarFranjasResultadoDto
{
    [JsonProperty("franjasCreadas")]
    public int FranjasCreadas { get; set; }
}


public class InfoPagoClinicaDto
{
    [JsonProperty("metodoPago")]
    public string? MetodoPago { get; set; }
    [JsonProperty("titular")]
    public string? Titular { get; set; }
    [JsonProperty("numeroOCuenta")]
    public string? NumeroOCuenta { get; set; }
    [JsonProperty("banco")]
    public string? Banco { get; set; }
    [JsonProperty("instrucciones")]
    public string? Instrucciones { get; set; }
    [JsonProperty("politicaDevolucion")]
    public string? PoliticaDevolucion { get; set; }
    [JsonProperty("activo")]
    public bool Activo { get; set; }
}
