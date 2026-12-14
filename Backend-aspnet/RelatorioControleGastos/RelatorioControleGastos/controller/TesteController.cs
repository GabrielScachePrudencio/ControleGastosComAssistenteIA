using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using RelatorioControleGastos.data;

namespace RelatorioControleGastos.controller;

[ApiController]
[Route("teste")]
public class TesteController : ControllerBase
{
    private readonly AppDbContext _db;

    public TesteController(AppDbContext db) => _db = db;

    [HttpGet]
    public async Task<IActionResult> Get() => Ok(await _db.Movimentacoes.CountAsync());

}

