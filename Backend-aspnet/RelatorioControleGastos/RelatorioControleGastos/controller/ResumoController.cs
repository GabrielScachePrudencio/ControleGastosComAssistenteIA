using System.Globalization;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using RelatorioControleGastos.security;
using RelatorioControleGastos.service;

namespace RelatorioControleGastos.controller;

[ApiController]
[Route("resumo")]
[Authorize]
public class ResumoController : ControllerBase
{
    private readonly ResumoService _service;

    public ResumoController(ResumoService service) => _service = service;

    // GET /resumo?mes=2026-12
    [HttpGet]
    public async Task<IActionResult> Get([FromQuery] string mes)
    {
        if (!DateOnly.TryParseExact(mes + "-01", "yyyy-MM-dd", CultureInfo.InvariantCulture,
                DateTimeStyles.None, out var inicioDoMes))
            return BadRequest(new { message = "Use mes no formato yyyy-MM, ex.: 2026-12" });

        return Ok(await _service.GerarAsync(User.GetUsuarioId(), inicioDoMes));
    }
}
