using RelatorioControleGastos.data;
using RelatorioControleGastos.models;

namespace RelatorioControleGastos.service;
    
public class CategoriaService 
{
    private readonly AppDbContext _db;

    
    public CategoriaService(AppDbContext db) => _db = db;

    public async Task<CategoriaResponse> AddAsync(long usuarioId, CategoriaRequest request)
    {
        var categoria = CategoriaMapper.ToEntity(request, usuarioId);

        _db.Categorias.Add(categoria);
        await _db.SaveChangesAsync();

        return CategoriaMapper.ToResponse(categoria);
    }
}

