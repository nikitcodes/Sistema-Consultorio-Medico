using System.Security.Claims;
using Microsoft.AspNetCore.Authentication;
using Microsoft.AspNetCore.Authentication.Cookies;
using Model.Dtos;
using Model.Rest;

namespace Vizvall_Frontend.Services;


public static class AuthEndpoints
{
    public static void MapAuthEndpoints(this WebApplication app)
    {
        app.MapPost("/auth/login", async (HttpContext http) =>
        {
            var form = await http.Request.ReadFormAsync();
            string usuario = form["usuario"].ToString().Trim();
            string contrasena = form["contrasena"].ToString();

            if (string.IsNullOrWhiteSpace(usuario) || string.IsNullOrEmpty(contrasena))
                return Results.Redirect("/login?error=" + Uri.EscapeDataString("Ingrese su DNI y su contraseña."));

            var servicio = new AuthRestService();
            SesionUsuarioDto? sesion = await servicio.LoginAsync(usuario, contrasena);
            if (sesion == null)
            {
                string mensaje = servicio.UltimoError ?? "No se pudo iniciar sesión.";
                return Results.Redirect("/login?error=" + Uri.EscapeDataString(mensaje));
            }

            string prefijo = sesion.TipoPersona switch
            {
                "MEDICO_GENERAL" => "Dr. ",
                "MEDICO_ESPECIALISTA" => "Dr(a). ",
                "PERSONAL_ENFERMERIA" => "Lic. ",
                _ => ""
            };

            var claims = new List<Claim>
            {
                new(ClaimTypes.NameIdentifier, sesion.PersonaId.ToString()),
                new(ClaimTypes.Name, prefijo + sesion.NombreCompleto),
                new(ClaimTypes.Role, sesion.Rol),
                new("dni", sesion.Dni ?? ""),
                new("tipoPersona", sesion.TipoPersona ?? ""),
                new("correo", sesion.Correo ?? ""),
                new("contrasenaEsDni", sesion.ContrasenaEsDni ? "true" : "false")
            };
            var identidad = new ClaimsIdentity(claims, CookieAuthenticationDefaults.AuthenticationScheme);
            await http.SignInAsync(CookieAuthenticationDefaults.AuthenticationScheme, new ClaimsPrincipal(identidad));

            return Results.Redirect("/inicio");
        }).DisableAntiforgery();

        app.MapGet("/auth/logout", async (HttpContext http) =>
        {
            await http.SignOutAsync(CookieAuthenticationDefaults.AuthenticationScheme);
            return Results.Redirect("/login");
        });
    }
}
