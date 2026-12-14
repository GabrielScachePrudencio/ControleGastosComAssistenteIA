using Microsoft.EntityFrameworkCore;
using RelatorioControleGastos.data;
using RelatorioControleGastos.models;

namespace RelatorioControleGastos.service;

public class ResumoService
{
    private readonly AppDbContext _db;

    public ResumoService(AppDbContext db) => _db = db;

    public async Task<ResumoResponse> GerarAsync(long usuarioId, DateOnly inicioDoMes)
    {
        var fimDoMes = inicioDoMes.AddMonths(1);

        // Aqui só monta a consulta; o SQL roda nos SumAsync
        var doMes = _db.Movimentacoes.Where(m =>
            m.UsuarioId == usuarioId &&
            m.DataMovimentacao >= inicioDoMes &&
            m.DataMovimentacao < fimDoMes);

        var receitas = await doMes.Where(m => m.Tipo == TipoMovimentacao.RECEITA).SumAsync(m => m.Valor);
        var despesas = await doMes.Where(m => m.Tipo == TipoMovimentacao.DESPESA).SumAsync(m => m.Valor);

        return new ResumoResponse(inicioDoMes.ToString("yyyy-MM"), receitas, despesas, receitas - despesas);
    }
}
