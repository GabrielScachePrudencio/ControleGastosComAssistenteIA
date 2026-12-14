namespace RelatorioControleGastos.models;
public class Movimentacao
    {
        public long Id { get; set; }
        public long UsuarioId { get; set; }
        public long CategoriaId { get; set; }
        public Categoria Categoria { get; set; } = null!;
        public TipoMovimentacao Tipo { get; set; }
        public string Descricao { get; set; } = "";
        public decimal Valor { get; set; }
        public DateOnly DataMovimentacao { get; set; }
    }