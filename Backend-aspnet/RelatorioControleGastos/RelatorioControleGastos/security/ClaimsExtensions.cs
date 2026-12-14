using System.Security.Claims;

namespace RelatorioControleGastos.security
{
    public static class ClaimsExtensions
    {
        public static long GetUsuarioId(this ClaimsPrincipal user) =>
            long.Parse(user.FindFirstValue("sub")!);
    }

}
