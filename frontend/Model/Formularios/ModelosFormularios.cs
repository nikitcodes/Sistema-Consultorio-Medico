using Model;
using Model.Dtos;
using System;
using System.Collections.Generic;
using System.ComponentModel.DataAnnotations;
using System.Text;

namespace Model.Formularios;

public class LoginFormModel
{
    public RolUsuario? Rol { get; set; }

    [Required(ErrorMessage = "Ingrese su DNI o Correo")]
    public string Usuario { get; set; } = string.Empty;

    [Required(ErrorMessage = "Ingrese su contraseña")]
    public string Contrasena { get; set; } = string.Empty;
}

public class RegistroPacienteFormModel
{
    [Required(ErrorMessage = "El DNI es obligatorio")]
    [StringLength(8, MinimumLength = 8, ErrorMessage = "El DNI debe tener 8 dígitos")]
    public string Dni { get; set; } = string.Empty;

    [Required(ErrorMessage = "Los nombres son obligatorios")]
    public string Nombres { get; set; } = string.Empty;

    [Required(ErrorMessage = "Los apellidos son obligatorios")]
    public string Apellidos { get; set; } = string.Empty;

    [Required(ErrorMessage = "El teléfono es obligatorio")]
    public string Telefono { get; set; } = string.Empty;

    [Required(ErrorMessage = "El correo es obligatorio")]
    [EmailAddress(ErrorMessage = "Formato de correo inválido")]
    public string Correo { get; set; } = string.Empty;

    [Required(ErrorMessage = "La fecha de nacimiento es obligatoria")]
    public DateTime? FechaNacimiento { get; set; }

    [Required(ErrorMessage = "El contacto de emergencia es obligatorio")]
    public string ContactoEmergencia { get; set; } = string.Empty;
}

public class MiPerfilFormModel
{
    [Required(ErrorMessage = "El teléfono es obligatorio")]
    public string Telefono { get; set; } = string.Empty;

    [Required(ErrorMessage = "El correo es obligatorio")]
    [EmailAddress(ErrorMessage = "Correo inválido")]
    public string Correo { get; set; } = string.Empty;

    [Required(ErrorMessage = "El contacto de emergencia es obligatorio")]
    public string ContactoEmergencia { get; set; } = string.Empty;
}

public class ReservarCitaFormModel
{
    [Required(ErrorMessage = "Seleccione un médico")]
    public string Medico { get; set; } = string.Empty;

    [Required(ErrorMessage = "Seleccione el tipo de servicio")]
    public TipoServicio TipoServicio { get; set; }

    [Required(ErrorMessage = "Seleccione una especialidad")]
    public string Especialidad { get; set; } = string.Empty;

    [Required(ErrorMessage = "Seleccione la fecha")]
    public DateTime? Fecha { get; set; }

    [Required(ErrorMessage = "Seleccione la hora")]
    public TimeOnly? Hora { get; set; }
}

public class ReprogramarCitaFormModel
{
    [Required(ErrorMessage = "La nueva fecha es obligatoria")]
    public DateTime? NuevaFecha { get; set; }

    [Required(ErrorMessage = "La nueva hora es obligatoria")]
    public TimeOnly? NuevaHora { get; set; }

    [Required]
    public CanalNotificacion Canal { get; set; }
}

public class CancelarCitaFormModel
{
    [Required(ErrorMessage = "El motivo es obligatorio")]
    public string Motivo { get; set; } = string.Empty;

    [Required]
    public CanalNotificacion Canal { get; set; }
}

public class ConfirmarPagoFormModel
{
    [Required(ErrorMessage = "El monto es obligatorio")]
    [Range(0.01, 100000, ErrorMessage = "Monto inválido")]
    public decimal? Monto { get; set; }

    [Required]
    public MetodoPago MetodoPago { get; set; }

    [Required(ErrorMessage = "La referencia de operación es obligatoria")]
    public string Referencia { get; set; } = string.Empty;

    [Required]
    public CanalNotificacion CanalNotificacion { get; set; }
}

public class TriajeFormModel
{
    [Required(ErrorMessage = "El paciente es obligatorio")]
    public string Paciente { get; set; } = string.Empty;

    public int? IdPaciente { get; set; }

    [Required(ErrorMessage = "El peso es obligatorio")]
    public decimal? Peso { get; set; }

    [Required(ErrorMessage = "La talla es obligatoria")]
    public decimal? Talla { get; set; }

    [Required(ErrorMessage = "La presión arterial es obligatoria")]
    public string PresionArterial { get; set; } = string.Empty;

    [Required(ErrorMessage = "La temperatura es obligatoria")]
    public decimal? Temperatura { get; set; }

    [Required(ErrorMessage = "La frecuencia cardíaca es obligatoria")]
    public int? FrecuenciaCardiaca { get; set; }

    public int? SaturacionOxigeno { get; set; }

    public int? IdEnfermero { get; set; }
}

public class HorarioFormModel
{
    public string Medico { get; set; } = string.Empty;

    public string Dia { get; set; } = string.Empty;

    [Required(ErrorMessage = "La fecha es obligatoria")]
    public DateTime? Fecha { get; set; } = DateTime.Today;

    [Required(ErrorMessage = "La hora de inicio es obligatoria")]
    public TimeOnly? HoraInicio { get; set; } = new TimeOnly(8, 0);

    [Required(ErrorMessage = "La hora de fin es obligatoria")]
    public TimeOnly? HoraFin { get; set; } = new TimeOnly(13, 0);
}

public class AtencionMedicaFormModel
{
    public int? IdAtencion { get; set; }

    public int? CitaAsociadaId { get; set; }

    [Required(ErrorMessage = "Seleccione un paciente")]
    public string Paciente { get; set; } = string.Empty;

    [Required(ErrorMessage = "El análisis clínico es obligatorio")]
    public string Analisis { get; set; } = string.Empty;

    [Required(ErrorMessage = "Las indicaciones son obligatorias")]
    public string Indicaciones { get; set; } = string.Empty;
}

public class RecetaFormModel
{
    [Required(ErrorMessage = "La atención asociada es obligatoria")]
    public int AtencionAsociadaId { get; set; }

    public List<MedicamentoRecetadoDto> Detalles { get; set; } = new();
}

public class EmitirRecetaFormModel
{
    [Required(ErrorMessage = "La atención asociada es obligatoria")]
    public string AtencionAsociada { get; set; } = string.Empty;

    [Required(ErrorMessage = "Seleccione un medicamento")]
    public string Medicamento { get; set; } = string.Empty;

    [Required(ErrorMessage = "Indique la dosis")]
    public string Dosis { get; set; } = string.Empty;

    [Required(ErrorMessage = "Indique la duración")]
    public string Duracion { get; set; } = string.Empty;
}

public class OrdenLaboratorioFormModel
{
    public int? AtencionMedicaId { get; set; }

    [Required(ErrorMessage = "El paciente es obligatorio")]
    public string Paciente { get; set; } = string.Empty;

    [Required(ErrorMessage = "El examen es obligatorio")]
    public string ExamenLaboratorio { get; set; } = string.Empty;

    [Required(ErrorMessage = "El médico solicitante es obligatorio")]
    public string MedicoSolicitante { get; set; } = string.Empty;
}

public class RegistroEcografiaFormModel
{
    [Required(ErrorMessage = "El paciente es obligatorio")]
    public string Paciente { get; set; } = string.Empty;

    [Required(ErrorMessage = "La región anatómica es obligatoria")]
    public string RegionAnatomica { get; set; } = string.Empty;

    [Required(ErrorMessage = "El informe o hallazgo es obligatorio")]
    public string Hallazgos { get; set; } = string.Empty;
}

public class RegistroCardiovascularFormModel
{
    [Required(ErrorMessage = "El paciente es obligatorio")]
    public string Paciente { get; set; } = string.Empty;

    [Required(ErrorMessage = "El tipo de curación/procedimiento es obligatorio")]
    public string TipoCuracion { get; set; } = string.Empty;

    [Required(ErrorMessage = "Los insumos son obligatorios")]
    public string Insumos { get; set; } = string.Empty;

    [Required(ErrorMessage = "El honorario es obligatorio")]
    public decimal? Honorario { get; set; }
}

public class CambioContrasenaFormModel
{
    [Required(ErrorMessage = "Ingrese su contraseña actual")]
    public string Actual { get; set; } = string.Empty;

    [Required(ErrorMessage = "Ingrese la nueva contraseña")]
    [StringLength(64, MinimumLength = 6, ErrorMessage = "La contraseña debe tener entre 6 y 64 caracteres")]
    public string Nueva { get; set; } = string.Empty;

    [Required(ErrorMessage = "Confirme la nueva contraseña")]
    [Compare(nameof(Nueva), ErrorMessage = "Las contraseñas no coinciden")]
    public string Confirmar { get; set; } = string.Empty;
}

public class AdministrativoFormModel
{
    [Required(ErrorMessage = "El DNI es obligatorio")]
    [RegularExpression(@"^\d{8}$", ErrorMessage = "El DNI debe tener 8 dígitos")]
    public string Dni { get; set; } = string.Empty;

    [Required(ErrorMessage = "Los nombres son obligatorios")]
    public string Nombres { get; set; } = string.Empty;

    [Required(ErrorMessage = "Los apellidos son obligatorios")]
    public string Apellidos { get; set; } = string.Empty;

    [RegularExpression(@"^(\d{9})?$", ErrorMessage = "El teléfono debe tener 9 dígitos")]
    public string Telefono { get; set; } = string.Empty;

    [RegularExpression(@"^([^@\s]+@[^@\s]+\.[^@\s]+)?$", ErrorMessage = "Correo inválido")]
    public string Correo { get; set; } = string.Empty;

    [Required(ErrorMessage = "La fecha de nacimiento es obligatoria")]
    public DateTime? FechaNacimiento { get; set; }

    [Required(ErrorMessage = "Seleccione el cargo")]
    public string Cargo { get; set; } = string.Empty;

    [Range(0, 100000, ErrorMessage = "Monto inválido")]
    public double BonificacionGestion { get; set; }
}

public class EnfermeraFormModel
{
    [Required(ErrorMessage = "El DNI es obligatorio")]
    public string Dni { get; set; } = string.Empty;

    [Required(ErrorMessage = "Los nombres son obligatorios")]
    public string Nombres { get; set; } = string.Empty;

    [Required(ErrorMessage = "Los apellidos son obligatorios")]
    public string Apellidos { get; set; } = string.Empty;

    [Required(ErrorMessage = "El teléfono es obligatorio")]
    public string Telefono { get; set; } = string.Empty;

    [Required(ErrorMessage = "El correo es obligatorio")]
    public string Correo { get; set; } = string.Empty;

    [Required(ErrorMessage = "La colegiatura CEP es obligatoria")]
    public string ColegiaturaCep { get; set; } = string.Empty;

    [Required(ErrorMessage = "El turno asignado es obligatorio")]
    public string TurnoAsignado { get; set; } = string.Empty;
}

public class MedicoGeneralFormModel
{
    [Required(ErrorMessage = "El DNI es obligatorio")]
    public string Dni { get; set; } = string.Empty;

    [Required(ErrorMessage = "Los nombres son obligatorios")]
    public string Nombres { get; set; } = string.Empty;

    [Required(ErrorMessage = "Los apellidos son obligatorios")]
    public string Apellidos { get; set; } = string.Empty;

    [Required(ErrorMessage = "El teléfono es obligatorio")]
    public string Telefono { get; set; } = string.Empty;

    [Required(ErrorMessage = "El correo es obligatorio")]
    [EmailAddress(ErrorMessage = "Formato de correo inválido")]
    public string Correo { get; set; } = string.Empty;

    [Required(ErrorMessage = "La fecha de nacimiento es obligatoria")]
    public DateTime? FechaNacimiento { get; set; }

    [Required(ErrorMessage = "El CMP es obligatorio")]
    public string Cmp { get; set; } = string.Empty;

    [Required(ErrorMessage = "El sueldo es obligatorio")]
    public decimal? Sueldo { get; set; }

    [Required(ErrorMessage = "El bono por ecografía es obligatorio")]
    public decimal? BonoEcografia { get; set; }

    [Required(ErrorMessage = "La cantidad del mes es obligatoria")]
    public int? CantidadMes { get; set; }
}

public class MedicoEspecialistaFormModel
{
    [Required(ErrorMessage = "El DNI es obligatorio")]
    public string Dni { get; set; } = string.Empty;

    [Required(ErrorMessage = "El CMP es obligatorio")]
    public string Cmp { get; set; } = string.Empty;

    [Required(ErrorMessage = "Los nombres son obligatorios")]
    public string Nombres { get; set; } = string.Empty;

    [Required(ErrorMessage = "Los apellidos son obligatorios")]
    public string Apellidos { get; set; } = string.Empty;

    [Required(ErrorMessage = "La especialidad es obligatoria")]
    public string Especialidad { get; set; } = string.Empty;

    public bool EsFreelance { get; set; }

    [Required(ErrorMessage = "El teléfono es obligatorio")]
    public string Telefono { get; set; } = string.Empty;

    [Required(ErrorMessage = "El correo es obligatorio")]
    [EmailAddress(ErrorMessage = "Formato de correo inválido")]
    public string Correo { get; set; } = string.Empty;

    [Required(ErrorMessage = "La fecha de nacimiento es obligatoria")]
    public DateTime? FechaNacimiento { get; set; }

    [Required(ErrorMessage = "El sueldo base es obligatorio")]
    public decimal? Sueldo { get; set; }

    [Required(ErrorMessage = "El % de honorario es obligatorio")]
    public decimal? PorcentajeHonorario { get; set; }

    public decimal? HonorariosAcumulados { get; set; }
}

public class CitaAdminFormModel
{
    [Required(ErrorMessage = "El paciente es obligatorio")]
    public string Paciente { get; set; } = string.Empty;

    [Required(ErrorMessage = "El médico es obligatorio")]
    public string Medico { get; set; } = string.Empty;

    [Required(ErrorMessage = "El servicio es obligatorio")]
    public string Servicio { get; set; } = string.Empty;

    [Required(ErrorMessage = "La fecha es obligatoria")]
    public DateTime? Fecha { get; set; }

    [Required(ErrorMessage = "La hora es obligatoria")]
    public TimeOnly? Hora { get; set; }

    [Required]
    public EstadoCita Estado { get; set; }
}

public class ConsultaMedicaServicioFormModel
{
    [Required(ErrorMessage = "La especialidad es obligatoria")]
    public string Especialidad { get; set; } = string.Empty;

    [Required(ErrorMessage = "El médico asignado es obligatorio")]
    public string MedicoAsignado { get; set; } = string.Empty;

    [Required(ErrorMessage = "La tarifa es obligatoria")]
    public decimal? Tarifa { get; set; }

    [Required(ErrorMessage = "El % de retención es obligatorio")]
    public decimal? PorcentajeRetencionCentro { get; set; }
}

public class ProcedimientoCardioServicioFormModel
{
    [Required(ErrorMessage = "El tipo de curación es obligatorio")]
    public string TipoCuracion { get; set; } = string.Empty;

    [Required(ErrorMessage = "La tarifa es obligatoria")]
    public decimal? Tarifa { get; set; }

    [Required(ErrorMessage = "El costo de insumos es obligatorio")]
    public decimal? CostoInsumos { get; set; }

    [Required(ErrorMessage = "El honorario del cirujano es obligatorio")]
    public decimal? HonorarioCirujano { get; set; }
}

public class ProcedimientoEcoServicioFormModel
{
    [Required(ErrorMessage = "La región anatómica es obligatoria")]
    public string RegionAnatomica { get; set; } = string.Empty;

    [Required(ErrorMessage = "La tarifa es obligatoria")]
    public decimal? Tarifa { get; set; }

    [Required(ErrorMessage = "El costo de insumos es obligatorio")]
    public decimal? CostoInsumos { get; set; }

    [Required(ErrorMessage = "La bonificación al médico es obligatoria")]
    public decimal? BonificacionMedico { get; set; }
}

public class ExamenLaboratorioServicioFormModel
{
    [Required(ErrorMessage = "El nombre del examen es obligatorio")]
    public string Nombre { get; set; } = string.Empty;

    [Required(ErrorMessage = "La tarifa es obligatoria")]
    public decimal? Tarifa { get; set; }

    [Required(ErrorMessage = "Las indicaciones de preparación son obligatorias")]
    public string IndicacionesPreparacion { get; set; } = string.Empty;

    [Required(ErrorMessage = "El laboratorio en convenio es obligatorio")]
    public string LaboratorioConvenio { get; set; } = string.Empty;
}

public class MedicamentoFormModel
{
    [Required(ErrorMessage = "El nombre es obligatorio")]
    public string Nombre { get; set; } = string.Empty;

    [Required(ErrorMessage = "La presentación es obligatoria")]
    public string Presentacion { get; set; } = string.Empty;

    [Required(ErrorMessage = "La concentración es obligatoria")]
    public string Concentracion { get; set; } = string.Empty;
}

public class DiagnosticoCie10FormModel
{
    [Required(ErrorMessage = "El código es obligatorio")]
    public string Codigo { get; set; } = string.Empty;

    [Required(ErrorMessage = "La descripción es obligatoria")]
    public string Descripcion { get; set; } = string.Empty;

    [Required(ErrorMessage = "La categoría es obligatoria")]
    public string Categoria { get; set; } = string.Empty;
}


public class GenerarFranjasFormModel
{
    [Required(ErrorMessage = "Ingrese el ID del médico")]
    [Range(1, int.MaxValue, ErrorMessage = "El ID del médico debe ser mayor a 0")]
    public int? IdMedico { get; set; }

    [Required(ErrorMessage = "La fecha de inicio es obligatoria")]
    public DateTime? Desde { get; set; } = DateTime.Today.AddDays(1);

    [Required(ErrorMessage = "La fecha de fin es obligatoria")]
    public DateTime? Hasta { get; set; } = DateTime.Today.AddDays(7);

    [Required(ErrorMessage = "Ingrese los minutos por cita")]
    [Range(10, 120, ErrorMessage = "Los minutos por cita deben estar entre 10 y 120")]
    public int? MinutosPorCita { get; set; } = 25;

    [Required(ErrorMessage = "La hora de inicio es obligatoria")]
    public TimeOnly? HoraInicio { get; set; } = new TimeOnly(8, 0);

    [Required(ErrorMessage = "La hora de fin es obligatoria")]
    public TimeOnly? HoraFin { get; set; } = new TimeOnly(13, 0);
}