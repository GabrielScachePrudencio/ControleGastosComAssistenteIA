using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using RelatorioControleGastos.data;
using RelatorioControleGastos.models;
using RelatorioControleGastos.security;
using RelatorioControleGastos.service;

namespace RelatorioControleGastos.controller
{

    [ApiController]
    [Route("categoria")]
    [Authorize]
    public class CategoriaController : ControllerBase
    {
        private readonly CategoriaService _service;

        public CategoriaController(CategoriaService d) => _service = d;

        [HttpPost]
        public async Task<IActionResult> Add(CategoriaRequest request)
        {
            var criada = await _service.AddAsync(User.GetUsuarioId(), request);
            return StatusCode(201, criada);
        }
    }
}
