namespace RelatorioControleGastos.models;

public static class CategoriaMapper
{
    // Request -> Entity (para criar)
    public static Categoria ToEntity(CategoriaRequest request, long usuarioId)
    {
        return new Categoria
        {
            UsuarioId = usuarioId, // sempre do token, nunca do request
            Nome = request.nome.Trim()
        };
    }

    // Request -> Entity existente (para atualizar)
    public static void UpdateEntity(Categoria categoria, CategoriaRequest request)
    {
        categoria.Nome = request.nome.Trim();
    }

    // Entity -> Response
    public static CategoriaResponse ToResponse(Categoria categoria)
    {
        return new CategoriaResponse(categoria.Id, categoria.Nome);
    }

    // Lista de Entity -> lista de Response
    public static List<CategoriaResponse> ToResponseList(IEnumerable<Categoria> categorias)
    {
        return categorias.Select(ToResponse).ToList();
    }
}


