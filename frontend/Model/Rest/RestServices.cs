using System;
using System.Collections.Generic;
using System.Net.Http;
using System.Text;
using System.Threading.Tasks;
using Model.Dtos;
using Newtonsoft.Json;

namespace Model.Rest;

public abstract class RestServiceBase
{
    protected static readonly HttpClient http = new HttpClient
    {
        Timeout = TimeSpan.FromSeconds(60)
    };

    protected abstract string EndpointPath { get; }

    protected string EndpointUrl => $"{ApiConfig.BaseUrl.TrimEnd('/')}/{EndpointPath.TrimStart('/')}";

    public string? UltimoError { get; protected set; }

    protected static string ExtraerMensajeError(HttpResponseMessage response, string? errorContent)
    {
        if (string.IsNullOrWhiteSpace(errorContent))
            return $"HTTP {(int)response.StatusCode}: {response.ReasonPhrase}";

        if (errorContent.Contains("<html", StringComparison.OrdinalIgnoreCase))
        {
            var preMatches = System.Text.RegularExpressions.Regex.Matches(errorContent, @"<pre>([\s\S]*?)<\/pre>", System.Text.RegularExpressions.RegexOptions.IgnoreCase);
            if (preMatches.Count > 0)
            {
                var root = preMatches[preMatches.Count - 1].Groups[1].Value.Trim();
                return $"Error del servidor: {root}";
            }
            var titleMatch = System.Text.RegularExpressions.Regex.Match(errorContent, @"<title>([\s\S]*?)<\/title>", System.Text.RegularExpressions.RegexOptions.IgnoreCase);
            if (titleMatch.Success)
            {
                return $"Error del servidor: {titleMatch.Groups[1].Value.Trim()}";
            }
            return $"Error del servidor (HTTP {(int)response.StatusCode})";
        }

        return errorContent;
    }

    public virtual async Task<List<T>> ListarAsync<T>(string subPath = "")
    {
        UltimoError = null;
        try
        {
            string url = string.IsNullOrEmpty(subPath) ? EndpointUrl : $"{EndpointUrl}/{subPath.TrimStart('/')}";
            var response = await http.GetAsync(url);
            if (response.IsSuccessStatusCode)
            {
                string json = await response.Content.ReadAsStringAsync();
                return JsonConvert.DeserializeObject<List<T>>(json) ?? new List<T>();
            }
            UltimoError = $"HTTP {(int)response.StatusCode}: {response.ReasonPhrase}";
        }
        catch (Exception ex)
        {
            UltimoError = ex.Message;
            Console.WriteLine($"[RestService] Error GET {EndpointUrl}: {ex.Message}");
        }
        return new List<T>();
    }

    public virtual async Task<T?> ObtenerPorIdAsync<T>(object id, string subPath = "")
    {
        UltimoError = null;
        try
        {
            string url = string.IsNullOrEmpty(subPath)
                ? $"{EndpointUrl}/{id}"
                : $"{EndpointUrl}/{subPath.TrimStart('/')}/{id}";

            var response = await http.GetAsync(url);
            if (response.IsSuccessStatusCode)
            {
                string json = await response.Content.ReadAsStringAsync();
                return JsonConvert.DeserializeObject<T>(json);
            }
            UltimoError = $"HTTP {(int)response.StatusCode}: {response.ReasonPhrase}";
        }
        catch (Exception ex)
        {
            UltimoError = ex.Message;
            Console.WriteLine($"[RestService] Error GET {EndpointUrl}/{id}: {ex.Message}");
        }
        return default;
    }

    public virtual async Task<bool> InsertarAsync<T>(T entity, string subPath = "")
    {
        UltimoError = null;
        try
        {
            string url = string.IsNullOrEmpty(subPath) ? EndpointUrl : $"{EndpointUrl}/{subPath.TrimStart('/')}";
            string jsonBody = JsonConvert.SerializeObject(entity);
            using var content = new StringContent(jsonBody, Encoding.UTF8, "application/json");

            var response = await http.PostAsync(url, content);
            if (response.IsSuccessStatusCode) return true;

            string errorContent = await response.Content.ReadAsStringAsync();
            UltimoError = ExtraerMensajeError(response, errorContent);
            Console.WriteLine($"[RestService] Error POST {url}: {UltimoError}");
        }
        catch (Exception ex)
        {
            UltimoError = ex.Message;
            Console.WriteLine($"[RestService] Excepción POST {EndpointUrl}: {ex.Message}");
        }
        return false;
    }

    public virtual async Task<bool> ActualizarAsync<T>(object id, T entity, string subPath = "")
    {
        UltimoError = null;
        try
        {
            string url = string.IsNullOrEmpty(subPath)
                ? $"{EndpointUrl}/{id}"
                : $"{EndpointUrl}/{subPath.TrimStart('/')}/{id}";

            string jsonBody = JsonConvert.SerializeObject(entity);
            using var content = new StringContent(jsonBody, Encoding.UTF8, "application/json");

            var response = await http.PutAsync(url, content);
            if (response.IsSuccessStatusCode) return true;

            string errorContent = await response.Content.ReadAsStringAsync();
            UltimoError = ExtraerMensajeError(response, errorContent);
            Console.WriteLine($"[RestService] Error PUT {url}: {UltimoError}");
        }
        catch (Exception ex)
        {
            UltimoError = ex.Message;
            Console.WriteLine($"[RestService] Excepción PUT {EndpointUrl}/{id}: {ex.Message}");
        }
        return false;
    }

    public virtual async Task<bool> EliminarAsync(object id, string subPath = "")
    {
        UltimoError = null;
        try
        {
            string url = string.IsNullOrEmpty(subPath)
                ? $"{EndpointUrl}/{id}"
                : $"{EndpointUrl}/{subPath.TrimStart('/')}/{id}";

            var response = await http.DeleteAsync(url);
            if (response.IsSuccessStatusCode) return true;

            string errorContent = await response.Content.ReadAsStringAsync();
            UltimoError = ExtraerMensajeError(response, errorContent);
        }
        catch (Exception ex)
        {
            UltimoError = ex.Message;
            Console.WriteLine($"[RestService] Excepción DELETE {EndpointUrl}/{id}: {ex.Message}");
        }
        return false;
    }

    public virtual async Task<T?> ObtenerAsync<T>(string subPath = "")
    {
        UltimoError = null;
        try
        {
            string url = string.IsNullOrEmpty(subPath) ? EndpointUrl : $"{EndpointUrl}/{subPath.TrimStart('/')}";
            var response = await http.GetAsync(url);
            if (response.IsSuccessStatusCode)
            {
                if (response.StatusCode == System.Net.HttpStatusCode.NoContent) return default;
                string json = await response.Content.ReadAsStringAsync();
                if (string.IsNullOrWhiteSpace(json)) return default;
                return JsonConvert.DeserializeObject<T>(json);
            }
            UltimoError = $"HTTP {(int)response.StatusCode}: {response.ReasonPhrase}";
        }
        catch (Exception ex)
        {
            UltimoError = ex.Message;
            Console.WriteLine($"[RestService] Error GET {EndpointUrl}/{subPath}: {ex.Message}");
        }
        return default;
    }

    public virtual async Task<TResponse?> PostAsync<TRequest, TResponse>(TRequest entity, string subPath = "")
    {
        UltimoError = null;
        try
        {
            string url = string.IsNullOrEmpty(subPath) ? EndpointUrl : $"{EndpointUrl}/{subPath.TrimStart('/')}";
            string jsonBody = JsonConvert.SerializeObject(entity);
            using var content = new StringContent(jsonBody, Encoding.UTF8, "application/json");

            var response = await http.PostAsync(url, content);
            if (response.IsSuccessStatusCode)
            {
                string json = await response.Content.ReadAsStringAsync();
                if (string.IsNullOrWhiteSpace(json)) return default;
                return JsonConvert.DeserializeObject<TResponse>(json);
            }

            string errorContent = await response.Content.ReadAsStringAsync();
            UltimoError = ExtraerMensajeError(response, errorContent);
            Console.WriteLine($"[RestService] Error POST {url}: {UltimoError}");
        }
        catch (Exception ex)
        {
            UltimoError = ex.Message;
            Console.WriteLine($"[RestService] Excepción POST {EndpointUrl}: {ex.Message}");
        }
        return default;
    }
}

public class PacienteRestService : RestServiceBase
{
    protected override string EndpointPath => "pacientes";
    public Task<List<PacienteDto>> ListarAsync() => ListarAsync<PacienteDto>();
    public Task<PacienteDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<PacienteDto>(id, "obtenerporID");
    public Task<bool> InsertarAsync(PacienteDto dto) => InsertarAsync<PacienteDto>(dto);
    public Task<bool> ActualizarAsync(int id, PacienteDto dto) => ActualizarAsync<PacienteDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}

public class MedicoGeneralRestService : RestServiceBase
{
    protected override string EndpointPath => "medicos-generales";
    public Task<List<MedicoGeneralDto>> ListarAsync() => ListarAsync<MedicoGeneralDto>();
    public Task<MedicoGeneralDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<MedicoGeneralDto>(id);
    public Task<List<MedicoGeneralDto>> ListarPorEspecialidadAsync(string especialidad) => ListarAsync<MedicoGeneralDto>($"especialidad/{Uri.EscapeDataString(especialidad)}");
    public Task<bool> InsertarAsync(MedicoGeneralDto dto) => InsertarAsync<MedicoGeneralDto>(dto);
    public Task<bool> ActualizarAsync(int id, MedicoGeneralDto dto) => ActualizarAsync<MedicoGeneralDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}

public class MedicoEspecialistaRestService : RestServiceBase
{
    protected override string EndpointPath => "medicos-especialistas";
    public Task<List<MedicoEspecialistaDto>> ListarAsync() => ListarAsync<MedicoEspecialistaDto>();
    public Task<MedicoEspecialistaDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<MedicoEspecialistaDto>(id);
    public Task<List<MedicoEspecialistaDto>> ListarPorEspecialidadAsync(string especialidad) => ListarAsync<MedicoEspecialistaDto>($"especialidad/{Uri.EscapeDataString(especialidad)}");
    public Task<bool> InsertarAsync(MedicoEspecialistaDto dto) => InsertarAsync<MedicoEspecialistaDto>(dto);
    public Task<bool> ActualizarAsync(int id, MedicoEspecialistaDto dto) => ActualizarAsync<MedicoEspecialistaDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}

public class PersonalEnfermeriaRestService : RestServiceBase
{
    protected override string EndpointPath => "enfermeras";
    public Task<List<PersonalEnfermeriaDto>> ListarAsync() => ListarAsync<PersonalEnfermeriaDto>();
    public Task<PersonalEnfermeriaDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<PersonalEnfermeriaDto>(id);
    public Task<bool> InsertarAsync(PersonalEnfermeriaDto dto) => InsertarAsync<PersonalEnfermeriaDto>(dto);
    public Task<bool> ActualizarAsync(int id, PersonalEnfermeriaDto dto) => ActualizarAsync<PersonalEnfermeriaDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}

public class PersonalAdministrativoRestService : RestServiceBase
{
    protected override string EndpointPath => "personal-administrativo";
    public Task<List<PersonalAdministrativoDto>> ListarAsync() => ListarAsync<PersonalAdministrativoDto>();
    public Task<PersonalAdministrativoDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<PersonalAdministrativoDto>(id);
    public Task<bool> InsertarAsync(PersonalAdministrativoDto dto) => InsertarAsync<PersonalAdministrativoDto>(dto);
    public Task<bool> ActualizarAsync(int id, PersonalAdministrativoDto dto) => ActualizarAsync<PersonalAdministrativoDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}

public class CitaMedicaRestService : RestServiceBase
{
    protected override string EndpointPath => "citas";
    public Task<List<CitaMedicaDto>> ListarAsync() => ListarAsync<CitaMedicaDto>();
    public Task<CitaMedicaDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<CitaMedicaDto>(id);
    public Task<bool> InsertarAsync(CitaMedicaDto dto) => InsertarAsync<CitaMedicaDto>(dto);
    public Task<bool> ActualizarAsync(int id, CitaMedicaDto dto) => ActualizarAsync<CitaMedicaDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);

    public Task<List<CitaMedicaDto>> ListarPorPacienteAsync(int idPaciente) => ListarAsync<CitaMedicaDto>($"paciente/{idPaciente}");
    public Task<CitaMedicaDto?> ObtenerProximaConfirmadaAsync(int idPaciente) => ObtenerAsync<CitaMedicaDto>($"paciente/{idPaciente}/proxima");
    public Task<List<CitaMedicaDto>> ListarProcedimientosRealizadosAsync(int idPaciente) => ListarAsync<CitaMedicaDto>($"paciente/{idPaciente}/procedimientos");
    public Task<CitaMedicaDto?> ObtenerPorIdYPacienteAsync(int id, int idPaciente) => ObtenerAsync<CitaMedicaDto>($"{id}/paciente/{idPaciente}");
    public Task<CitaMedicaDto?> ReservarCitaAsync(ReservaCitaInputDto dto) => PostAsync<ReservaCitaInputDto, CitaMedicaDto>(dto, "reservar");
}

public class ConsultaMedicaRestService : RestServiceBase
{
    protected override string EndpointPath => "consultas-medicas";
    public Task<List<ConsultaMedicaDto>> ListarAsync() => ListarAsync<ConsultaMedicaDto>();
    public Task<ConsultaMedicaDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<ConsultaMedicaDto>(id);
    public Task<ConsultaMedicaDto?> ObtenerPorMedicoAsync(int idMedico) => ObtenerAsync<ConsultaMedicaDto>($"medico/{idMedico}");
    public Task<bool> InsertarAsync(ConsultaMedicaDto dto) => InsertarAsync<ConsultaMedicaDto>(dto);
    public Task<bool> ActualizarAsync(int id, ConsultaMedicaDto dto) => ActualizarAsync<ConsultaMedicaDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}

public class ExamenLaboratorioRestService : RestServiceBase
{
    protected override string EndpointPath => "servicios/laboratorio";
    public Task<List<ExamenLaboratorioDto>> ListarAsync() => ListarAsync<ExamenLaboratorioDto>();
    public Task<ExamenLaboratorioDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<ExamenLaboratorioDto>(id);
    public Task<bool> InsertarAsync(ExamenLaboratorioDto dto) => InsertarAsync<ExamenLaboratorioDto>(dto);
    public Task<bool> ActualizarAsync(int id, ExamenLaboratorioDto dto) => ActualizarAsync<ExamenLaboratorioDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}

public class ProcedimientoCardioRestService : RestServiceBase
{
    protected override string EndpointPath => "servicios/cardiovascular";
    public Task<List<ProcedimientoCardiovascularDto>> ListarAsync() => ListarAsync<ProcedimientoCardiovascularDto>();
    public Task<ProcedimientoCardiovascularDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<ProcedimientoCardiovascularDto>(id);
    public Task<bool> InsertarAsync(ProcedimientoCardiovascularDto dto) => InsertarAsync<ProcedimientoCardiovascularDto>(dto);
    public Task<bool> ActualizarAsync(int id, ProcedimientoCardiovascularDto dto) => ActualizarAsync<ProcedimientoCardiovascularDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}

public class ProcedimientoEcoRestService : RestServiceBase
{
    protected override string EndpointPath => "servicios/ecografias";
    public Task<List<ProcedimientoEcografiaDto>> ListarAsync() => ListarAsync<ProcedimientoEcografiaDto>();
    public Task<ProcedimientoEcografiaDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<ProcedimientoEcografiaDto>(id);
    public Task<bool> InsertarAsync(ProcedimientoEcografiaDto dto) => InsertarAsync<ProcedimientoEcografiaDto>(dto);
    public Task<bool> ActualizarAsync(int id, ProcedimientoEcografiaDto dto) => ActualizarAsync<ProcedimientoEcografiaDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}

public class MedicamentoRestService : RestServiceBase
{
    protected override string EndpointPath => "medicamentos";
    public Task<List<MedicamentoDto>> ListarAsync() => ListarAsync<MedicamentoDto>();
    public Task<MedicamentoDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<MedicamentoDto>(id);
    public Task<bool> InsertarAsync(MedicamentoDto dto) => InsertarAsync<MedicamentoDto>(dto);
    public Task<bool> ActualizarAsync(int id, MedicamentoDto dto) => ActualizarAsync<MedicamentoDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}

public class DiagnosticoCie10RestService : RestServiceBase
{
    protected override string EndpointPath => "diagnosticos-cie10";
    public Task<List<DiagnosticoCie10Dto>> ListarAsync() => ListarAsync<DiagnosticoCie10Dto>();
    public Task<DiagnosticoCie10Dto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<DiagnosticoCie10Dto>(id);
    public Task<bool> InsertarAsync(DiagnosticoCie10Dto dto) => InsertarAsync<DiagnosticoCie10Dto>(dto);
    public Task<bool> ActualizarAsync(int id, DiagnosticoCie10Dto dto) => ActualizarAsync<DiagnosticoCie10Dto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}


public class HorarioPlantillaRestService : RestServiceBase
{
    private static readonly HttpClient httpGeneracion = new HttpClient
    {
        Timeout = TimeSpan.FromMinutes(2)
    };

    protected override string EndpointPath => "horarios";
    public Task<List<HorarioDisponibilidadDto>> ListarAsync() => ListarAsync<HorarioDisponibilidadDto>();
    public Task<HorarioDisponibilidadDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<HorarioDisponibilidadDto>(id);
    public Task<bool> InsertarAsync(HorarioDisponibilidadDto dto) => InsertarAsync<HorarioDisponibilidadDto>(dto);
    public Task<bool> ActualizarAsync(int id, HorarioDisponibilidadDto dto) => ActualizarAsync<HorarioDisponibilidadDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);

    public Task<List<HorarioDisponibilidadDto>> ListarDisponiblesAsync(int idMedico, string fecha) =>
        ListarAsync<HorarioDisponibilidadDto>($"disponibles/medico/{idMedico}/fecha/{Uri.EscapeDataString(fecha)}");

    public Task<VistaPreviaDto?> PrevisualizarAsync(SolicitudGeneracionDto dto) =>
        PostAsync<SolicitudGeneracionDto, VistaPreviaDto>(dto, "previsualizar");

    public async Task<GenerarFranjasResultadoDto?> GenerarAsync(SolicitudGeneracionDto dto)
    {
        UltimoError = null;
        try
        {
            string url = $"{EndpointUrl}/generar";
            string jsonBody = JsonConvert.SerializeObject(dto);
            using var content = new StringContent(jsonBody, Encoding.UTF8, "application/json");

            var response = await httpGeneracion.PostAsync(url, content);
            string body = await response.Content.ReadAsStringAsync();

            if (response.IsSuccessStatusCode)
                return JsonConvert.DeserializeObject<GenerarFranjasResultadoDto>(body);

            UltimoError = ExtraerMensajeError(response, body);
        }
        catch (TaskCanceledException)
        {
            UltimoError = "El servidor tardó demasiado en responder. Revisa la agenda: es posible que las franjas sí se hayan creado.";
        }
        catch (Exception ex)
        {
            UltimoError = ex.Message;
            Console.WriteLine($"[RestService] Excepción POST {EndpointUrl}/generar: {ex.Message}");
        }
        return null;
    }
}

public class PagoRestService : RestServiceBase
{
    protected override string EndpointPath => "pagos";
    public Task<List<PagoDto>> VerificacionAsync() => ListarAsync<PagoDto>("verificacion");
    public Task<List<PagoDto>> PorReembolsarAsync() => ListarAsync<PagoDto>("por-reembolsar");
    public Task<List<PagoDto>> EstancadosAsync(int minutos) => ListarAsync<PagoDto>($"estancados?minutos={minutos}");
    public Task<List<InfoPagoClinicaDto>> InfoClinicaAsync() => ListarAsync<InfoPagoClinicaDto>("info-clinica");
    public Task<List<PagoDto>> BandejaAsync(string ruta) => ListarAsync<PagoDto>(ruta);
    public Task<PagoDto?> EvidenciaAsync(int id, string referencia, string? url, string? hash) =>
        PostAsync<object, PagoDto>(new { referenciaOperacion = referencia, comprobanteUrl = url, comprobanteHash = hash }, $"{id}/evidencia");
    public Task<PagoDto?> ValidarAsync(int id, int admin, string estado, string razon, string nota, double monto) =>
        PostAsync<object, PagoDto>(new { idAdmin = admin, nuevoEstado = estado, razonCaso = razon, nota, montoAprobado = monto }, $"{id}/validar-admin");
    public Task<PagoDto?> ReembolsarAsync(int id, int admin, double monto, string nota) =>
        PostAsync<object, PagoDto>(new { idAdmin = admin, monto, nota }, $"{id}/reembolsar");
    public Task<List<PagoDto>> ListarAsync() => ListarAsync<PagoDto>();
    public Task<PagoDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<PagoDto>(id);
    public Task<bool> InsertarAsync(PagoDto dto) => InsertarAsync<PagoDto>(dto);
    public Task<bool> ActualizarAsync(int id, PagoDto dto) => ActualizarAsync<PagoDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}

public class ReporteRestService : RestServiceBase
{
    protected override string EndpointPath => "reportes";

    public async Task<ReporteFinancieroDto?> ObtenerFinancieroAsync(string inicio, string fin)
    {
        UltimoError = null;
        try
        {
            string url = $"{EndpointUrl}/financiero?inicio={inicio}&fin={fin}";
            var response = await http.GetAsync(url);
            if (response.IsSuccessStatusCode)
            {
                string json = await response.Content.ReadAsStringAsync();
                return JsonConvert.DeserializeObject<ReporteFinancieroDto>(json);
            }
            UltimoError = $"HTTP {(int)response.StatusCode}";
        }
        catch (Exception ex)
        {
            UltimoError = ex.Message;
            Console.WriteLine($"[ReporteRestService] Error GET financiero: {ex.Message}");
        }
        return null;
    }

    public async Task<byte[]?> ObtenerFinancieroPdfAsync(string inicio, string fin, decimal metaDiaria = 2000m)
    {
        UltimoError = null;
        try
        {
            string metaStr = metaDiaria.ToString(System.Globalization.CultureInfo.InvariantCulture);
            string url = $"{EndpointUrl}/financiero/pdf?inicio={Uri.EscapeDataString(inicio)}&fin={Uri.EscapeDataString(fin)}&metaDiaria={metaStr}";
            var response = await http.GetAsync(url);
            if (response.IsSuccessStatusCode)
            {
                return await response.Content.ReadAsByteArrayAsync();
            }
            string errorContent = await response.Content.ReadAsStringAsync();
            UltimoError = ExtraerMensajeError(response, errorContent);
        }
        catch (Exception ex)
        {
            UltimoError = ex.Message;
            Console.WriteLine($"[ReporteRestService] Error GET financiero/pdf: {ex.Message}");
        }
        return null;
    }

    public async Task<ReporteFinancieroDto?> ObtenerRentabilidadHoyAsync()
    {
        UltimoError = null;
        try
        {
            string url = $"{EndpointUrl}/rentabilidad-hoy";
            var response = await http.GetAsync(url);
            if (response.IsSuccessStatusCode)
            {
                string json = await response.Content.ReadAsStringAsync();
                return JsonConvert.DeserializeObject<ReporteFinancieroDto>(json);
            }
            UltimoError = $"HTTP {(int)response.StatusCode}";
        }
        catch (Exception ex)
        {
            UltimoError = ex.Message;
            Console.WriteLine($"[ReporteRestService] Error GET rentabilidad-hoy: {ex.Message}");
        }
        return null;
    }
}

public class AtencionMedicaRestService : RestServiceBase
{
    protected override string EndpointPath => "atenciones";
    public Task<List<AtencionMedicaDto>> ListarAsync() => ListarAsync<AtencionMedicaDto>();
    public Task<AtencionMedicaDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<AtencionMedicaDto>(id);
    public Task<AtencionMedicaDto?> ObtenerPorIdYPacienteAsync(int id, int idPaciente) => ObtenerAsync<AtencionMedicaDto>($"{id}/paciente/{idPaciente}");
    public Task<bool> InsertarAsync(AtencionMedicaDto dto) => InsertarAsync<AtencionMedicaDto>(dto);

    public async Task<AtencionMedicaDto?> InsertarConRespuestaAsync(AtencionMedicaDto dto)
    {
        var respuesta = await PostAsync<AtencionMedicaDto, AtencionMedicaDto>(dto);
        if (respuesta != null && respuesta.IdAtencion > 0)
        {
            dto.IdAtencion = respuesta.IdAtencion;
            return respuesta;
        }

        bool ok = await InsertarAsync(dto);
        if (ok)
        {
            try
            {
                var todos = await ListarAsync();
                var nuevo = todos?.OrderByDescending(x => x.IdAtencion).FirstOrDefault();
                if (nuevo != null && nuevo.IdAtencion > 0)
                {
                    dto.IdAtencion = nuevo.IdAtencion;
                    return nuevo;
                }
            }
            catch { }
            return dto;
        }
        return null;
    }

    public async Task<AtencionMedicaDto?> ObtenerPorCitaAsync(int idCita)
    {
        var porRuta = await ObtenerAsync<AtencionMedicaDto>($"por-cita/{idCita}");
        if (porRuta != null && porRuta.IdAtencion > 0) return porRuta;

        var todas = await ListarAsync();
        return todas?.FirstOrDefault(a => a.CitaAsociada != null && a.CitaAsociada.IdCita == idCita);
    }

    public Task<bool> ActualizarAsync(int id, AtencionMedicaDto dto) => ActualizarAsync<AtencionMedicaDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}

public class HistoriaClinicaRestService : RestServiceBase
{
    protected override string EndpointPath => "historias-clinicas";
    public Task<List<HistoriaClinicaDto>> ListarAsync() => ListarAsync<HistoriaClinicaDto>();
    public Task<HistoriaClinicaDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<HistoriaClinicaDto>(id);
    public Task<HistoriaClinicaDto?> ObtenerPorPacienteAsync(int idPaciente) => ObtenerAsync<HistoriaClinicaDto>($"paciente/{idPaciente}");
    public Task<bool> InsertarAsync(HistoriaClinicaDto dto) => InsertarAsync<HistoriaClinicaDto>(dto);
    public Task<bool> ActualizarAsync(int id, HistoriaClinicaDto dto) => ActualizarAsync<HistoriaClinicaDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}

public class RecetaRestService : RestServiceBase
{
    protected override string EndpointPath => "recetas";
    public Task<List<RecetaDto>> ListarAsync() => ListarAsync<RecetaDto>();
    public Task<RecetaDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<RecetaDto>(id);
    public Task<bool> InsertarAsync(RecetaDto dto) => InsertarAsync<RecetaDto>(dto);
    public Task<RecetaDto?> InsertarConRespuestaAsync(RecetaDto dto) => PostAsync<RecetaDto, RecetaDto>(dto);
    public Task<bool> ActualizarAsync(int id, RecetaDto dto) => ActualizarAsync<RecetaDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}

public class TriajeRestService : RestServiceBase
{
    protected override string EndpointPath => "triajes";
    public Task<List<TriajeDto>> ListarAsync() => ListarAsync<TriajeDto>();
    public Task<TriajeDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<TriajeDto>(id);

    private static readonly Dictionary<int, PacienteDto> _pacientesPorTriajeCache = new();
    private static readonly Dictionary<int, string> _derivacionesCache = new();

    private static bool TieneDatosPaciente(PacienteDto? p) =>
        p != null && (
            !string.IsNullOrWhiteSpace(p.Nombres) ||
            !string.IsNullOrWhiteSpace(p.Apellidos) ||
            !string.IsNullOrWhiteSpace(p.Dni));

    public async Task<bool> InsertarAsync(TriajeDto dto)
    {
        UltimoError = null;
        try
        {
            var creado = await PostAsync<TriajeDto, TriajeDto>(dto);
            if (creado != null && creado.IdTriaje > 0)
            {
                dto.IdTriaje = creado.IdTriaje;
                var pacCompleto = TieneDatosPaciente(creado.Paciente) ? creado.Paciente
                    : (TieneDatosPaciente(dto.Paciente) ? dto.Paciente : null);
                if (pacCompleto != null)
                {
                    _pacientesPorTriajeCache[creado.IdTriaje] = pacCompleto;
                }
                if (!string.IsNullOrWhiteSpace(dto.Derivacion))
                {
                    _derivacionesCache[creado.IdTriaje] = dto.Derivacion;
                }
                return true;
            }

            bool ok = await InsertarAsync<TriajeDto>(dto);
            if (ok)
            {
                try
                {
                    var todos = await ListarAsync();
                    var nuevo = todos?.OrderByDescending(x => x.IdTriaje).FirstOrDefault();
                    if (nuevo != null && nuevo.IdTriaje > 0)
                    {
                        dto.IdTriaje = nuevo.IdTriaje;
                        var pacCompleto = TieneDatosPaciente(nuevo.Paciente) ? nuevo.Paciente
                            : (TieneDatosPaciente(dto.Paciente) ? dto.Paciente : null);
                        if (pacCompleto != null)
                        {
                            _pacientesPorTriajeCache[nuevo.IdTriaje] = pacCompleto;
                        }
                        if (!string.IsNullOrWhiteSpace(dto.Derivacion))
                        {
                            _derivacionesCache[nuevo.IdTriaje] = dto.Derivacion;
                        }
                    }
                }
                catch { }
                return true;
            }
        }
        catch (Exception ex)
        {
            UltimoError = ex.Message;
            Console.WriteLine($"[TriajeRestService] Error en InsertarAsync: {ex.Message}");
        }
        return false;
    }

    public Task<bool> ActualizarAsync(int id, TriajeDto dto)
    {
        if (TieneDatosPaciente(dto.Paciente))
        {
            _pacientesPorTriajeCache[id] = dto.Paciente!;
        }
        if (!string.IsNullOrWhiteSpace(dto.Derivacion))
        {
            _derivacionesCache[id] = dto.Derivacion;
        }
        return ActualizarAsync<TriajeDto>(id, dto);
    }

    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);

    public async Task<List<TriajeDto>> ListarConDetallesAsync()
    {
        var triajes = await ListarAsync();
        try
        {
            var atencionService = new AtencionMedicaRestService();
            var atenciones = await atencionService.ListarAsync();
            var atencionPorTriaje = new Dictionary<int, AtencionMedicaDto>();
            if (atenciones != null && atenciones.Count > 0)
            {
                foreach (var a in atenciones)
                {
                    if (a.Triaje != null && a.Triaje.IdTriaje > 0 && !atencionPorTriaje.ContainsKey(a.Triaje.IdTriaje))
                    {
                        atencionPorTriaje[a.Triaje.IdTriaje] = a;
                    }
                }
            }

            foreach (var t in triajes)
            {
                if (!TieneDatosPaciente(t.Paciente))
                {
                    if (_pacientesPorTriajeCache.TryGetValue(t.IdTriaje, out var pacCache) && TieneDatosPaciente(pacCache))
                    {
                        t.Paciente = pacCache;
                    }
                    else if (atencionPorTriaje.TryGetValue(t.IdTriaje, out var atencion))
                    {
                        t.Paciente = atencion.CitaAsociada?.Paciente ?? atencion.HistoriaClinica?.Paciente ?? t.Paciente;
                    }
                }

                if (_derivacionesCache.TryGetValue(t.IdTriaje, out var derivCache))
                {
                    t.Derivacion = derivCache;
                }
                else if (atencionPorTriaje.TryGetValue(t.IdTriaje, out var atencion) && string.IsNullOrWhiteSpace(t.Derivacion))
                {
                    var esp = atencion.CitaAsociada?.Medico?.Especialidad;
                    var med = atencion.CitaAsociada?.Medico?.NombreCompleto;
                    t.Derivacion = !string.IsNullOrWhiteSpace(esp) ? esp : (!string.IsNullOrWhiteSpace(med) ? med : "Med. General");
                }
            }
        }
        catch (Exception ex)
        {
            Console.WriteLine($"[TriajeRestService] Error al asociar atenciones: {ex.Message}");
        }
        return triajes;
    }

    public async Task<TriajeDto?> ObtenerPorIdConDetallesAsync(int id)
    {
        var triaje = await ObtenerPorIdAsync(id);
        if (triaje == null) return null;
        try
        {
            if (!TieneDatosPaciente(triaje.Paciente))
            {
                if (_pacientesPorTriajeCache.TryGetValue(id, out var pacCache) && TieneDatosPaciente(pacCache))
                {
                    triaje.Paciente = pacCache;
                }
                else
                {
                    var atencionService = new AtencionMedicaRestService();
                    var atenciones = await atencionService.ListarAsync();
                    var atencion = atenciones?.Find(a => a.Triaje != null && a.Triaje.IdTriaje == id);
                    if (atencion != null)
                    {
                        triaje.Paciente = atencion.CitaAsociada?.Paciente ?? atencion.HistoriaClinica?.Paciente ?? triaje.Paciente;
                        var esp = atencion.CitaAsociada?.Medico?.Especialidad;
                        var med = atencion.CitaAsociada?.Medico?.NombreCompleto;
                        triaje.Derivacion = !string.IsNullOrWhiteSpace(esp) ? esp : (!string.IsNullOrWhiteSpace(med) ? med : "Med. General");
                    }
                }
            }

            if (_derivacionesCache.TryGetValue(id, out var derivCache))
            {
                triaje.Derivacion = derivCache;
            }
        }
        catch (Exception ex)
        {
            Console.WriteLine($"[TriajeRestService] Error al asociar atención a triaje {id}: {ex.Message}");
        }
        return triaje;
    }
}

public class OrdenLaboratorioRestService : RestServiceBase
{
    protected override string EndpointPath => "ordenes-laboratorio";
    public Task<List<OrdenLaboratorioDto>> ListarAsync() => ListarAsync<OrdenLaboratorioDto>();
    public Task<OrdenLaboratorioDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<OrdenLaboratorioDto>(id);
    public Task<List<OrdenLaboratorioDto>> ListarPorPacienteAsync(int idPaciente) => ListarAsync<OrdenLaboratorioDto>($"paciente/{idPaciente}");
    public Task<OrdenLaboratorioDto?> ObtenerPorCodigoYPacienteAsync(string codigoOrden, int idPaciente) =>
        ObtenerAsync<OrdenLaboratorioDto>($"codigo/{Uri.EscapeDataString(codigoOrden)}/paciente/{idPaciente}");
    public Task<bool> InsertarAsync(OrdenLaboratorioDto dto) => InsertarAsync<OrdenLaboratorioDto>(dto);
    public Task<bool> ActualizarAsync(int id, OrdenLaboratorioDto dto) => ActualizarAsync<OrdenLaboratorioDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}

public class EspecialidadRestService : RestServiceBase
{
    protected override string EndpointPath => "especialidades";
    public Task<List<string>> ListarAsync() => ListarAsync<string>();
}

public class LaboratorioExternoRestService : RestServiceBase
{
    protected override string EndpointPath => "laboratorios-externos";
    public Task<List<LaboratorioExternoDto>> ListarAsync() => ListarAsync<LaboratorioExternoDto>();
    public Task<LaboratorioExternoDto?> ObtenerPorIdAsync(int id) => ObtenerPorIdAsync<LaboratorioExternoDto>(id);
    public Task<bool> InsertarAsync(LaboratorioExternoDto dto) => InsertarAsync<LaboratorioExternoDto>(dto);
    public Task<bool> ActualizarAsync(int id, LaboratorioExternoDto dto) => ActualizarAsync<LaboratorioExternoDto>(id, dto);
    public Task<bool> EliminarAsync(int id) => EliminarAsync((object)id);
}

public class AuthRestService : RestServiceBase
{
    protected override string EndpointPath => "auth";

    public Task<SesionUsuarioDto?> LoginAsync(string usuario, string contrasena) =>
        PostAsync<LoginRequestDto, SesionUsuarioDto>(
            new LoginRequestDto { Usuario = usuario, Contrasena = contrasena }, "login");

    public Task<SesionUsuarioDto?> RegistrarPacienteAsync(RegistroPacienteRequestDto dto) =>
        PostAsync<RegistroPacienteRequestDto, SesionUsuarioDto>(dto, "registro");

    public Task<bool> CambiarContrasenaAsync(int personaId, string actual, string nueva) =>
        ActualizarAsync(personaId, new CambioContrasenaDto { ContrasenaActual = actual, ContrasenaNueva = nueva }, "contrasena");

    public Task<bool> RestablecerContrasenaAsync(int personaId) =>
        ActualizarAsync(personaId, new { }, "restablecer");
}
