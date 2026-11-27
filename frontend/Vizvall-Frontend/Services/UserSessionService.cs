using System;
using System.Security.Claims;
using System.Threading.Tasks;
using Microsoft.AspNetCore.Components.Authorization;
using Model;
using Model.Dtos;
using Model.Rest;

namespace Vizvall_Frontend.Services;

public class UserSessionService
{
    private readonly AuthRestService _authService = new();
    private readonly AuthenticationStateProvider _authState;

    private bool? _contrasenaEsDniLocal;

    public UserSessionService(AuthenticationStateProvider authState)
    {
        _authState = authState;
    }

    private ClaimsPrincipal Principal =>
        _authState.GetAuthenticationStateAsync() is { IsCompletedSuccessfully: true } t
            ? t.Result.User
            : new ClaimsPrincipal(new ClaimsIdentity());

    public bool IsAuthenticated => Principal.Identity?.IsAuthenticated == true;

    public RolUsuario Rol => Principal.FindFirst(ClaimTypes.Role)?.Value switch
    {
        "MEDICO" => RolUsuario.Medico,
        "ENFERMERA" => RolUsuario.Enfermera,
        "ADMINISTRADOR" => RolUsuario.Administrador,
        _ => RolUsuario.Paciente
    };

    public string Usuario => Dni;
    public string NombreCompleto => Principal.FindFirst(ClaimTypes.Name)?.Value ?? string.Empty;
    public string Dni => Principal.FindFirst("dni")?.Value ?? string.Empty;
    public string Correo => Principal.FindFirst("correo")?.Value ?? string.Empty;

    public int? PersonaId =>
        int.TryParse(Principal.FindFirst(ClaimTypes.NameIdentifier)?.Value, out int id) ? id : null;

    public string TipoPersona => Principal.FindFirst("tipoPersona")?.Value ?? string.Empty;

    public bool ContrasenaEsDni =>
        _contrasenaEsDniLocal ?? (Principal.FindFirst("contrasenaEsDni")?.Value == "true");

    public event Action? OnChange;

    public string RolNombre => Rol switch
    {
        RolUsuario.Paciente => "Paciente",
        RolUsuario.Medico => "Médico",
        RolUsuario.Enfermera => "Enfermería",
        RolUsuario.Administrador => "Administrador",
        _ => "Usuario"
    };

    public string RolBadgeClass => Rol switch
    {
        RolUsuario.Paciente => "bg-danger",
        RolUsuario.Medico => "bg-primary",
        RolUsuario.Enfermera => "bg-warning text-dark",
        RolUsuario.Administrador => "bg-secondary",
        _ => "bg-dark"
    };

    public string RolIcono => Rol switch
    {
        RolUsuario.Paciente => "bi-person-heart",
        RolUsuario.Medico => "bi-hospital",
        RolUsuario.Enfermera => "bi-clipboard2-pulse",
        RolUsuario.Administrador => "bi-shield-shaded",
        _ => "bi-person"
    };

    public string ModuloTitulo => Rol switch
    {
        RolUsuario.Paciente => "Portal del Paciente",
        RolUsuario.Medico => "Médico y Especialistas",
        RolUsuario.Enfermera => "Enfermería y Triaje",
        RolUsuario.Administrador => "Administración General",
        _ => "Módulo Clínico"
    };

    public string ModuloDescripcion => Rol switch
    {
        RolUsuario.Paciente => "Gestión de citas médicas, historial clínico personal y resultados de análisis.",
        RolUsuario.Medico => "Atenciones médicas, diagnósticos CIE-10, recetas y consulta de agenda clínica.",
        RolUsuario.Enfermera => "Control de signos vitales, registro de triaje y gestión de muestras de laboratorio.",
        RolUsuario.Administrador => "Supervisión general, reportería financiera, personal de salud y servicios médicos.",
        _ => "Acceso a servicios del centro médico."
    };

    public async Task CambiarContrasenaAsync(string actual, string nueva)
    {
        if (PersonaId is null) throw new InvalidOperationException("No hay una sesión activa.");
        bool ok = await _authService.CambiarContrasenaAsync(PersonaId.Value, actual, nueva);
        if (!ok) throw new InvalidOperationException(_authService.UltimoError ?? "No se pudo cambiar la contraseña.");
        _contrasenaEsDniLocal = nueva == Dni;
        NotifyStateChanged();
    }

    public async Task RestablecerContrasenaAsync(int personaId)
    {
        bool ok = await _authService.RestablecerContrasenaAsync(personaId);
        if (!ok) throw new InvalidOperationException(_authService.UltimoError ?? "No se pudo restablecer la contraseña.");
    }

    private void NotifyStateChanged() => OnChange?.Invoke();
}
