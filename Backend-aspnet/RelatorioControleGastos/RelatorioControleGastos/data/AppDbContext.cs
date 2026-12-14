using Microsoft.EntityFrameworkCore;
using RelatorioControleGastos.models;

namespace RelatorioControleGastos.data;
public class AppDbContext : DbContext
{
    public AppDbContext(DbContextOptions<AppDbContext> options) : base(options) { }

    public DbSet<Movimentacao> Movimentacoes => Set<Movimentacao>();
    public DbSet<Categoria> Categorias => Set<Categoria>();

    protected override void OnModelCreating(ModelBuilder mb)
    {
        mb.Entity<Categoria>(e =>
        {
            e.ToTable("categoria");
            e.Property(c => c.Id).HasColumnName("id");
            e.Property(c => c.UsuarioId).HasColumnName("usuario_id");
            e.Property(c => c.Nome).HasColumnName("nome");
        });

        mb.Entity<Movimentacao>(e =>
        {
            e.ToTable("movimentacao");
            e.Property(m => m.Id).HasColumnName("id");
            e.Property(m => m.UsuarioId).HasColumnName("usuario_id");
            e.Property(m => m.CategoriaId).HasColumnName("categoria_id");
            e.Property(m => m.Tipo).HasColumnName("tipo").HasConversion<string>();
            e.Property(m => m.Descricao).HasColumnName("descricao");
            e.Property(m => m.Valor).HasColumnName("valor").HasPrecision(12, 2);
            e.Property(m => m.DataMovimentacao).HasColumnName("data_movimentacao");
            e.HasOne(m => m.Categoria).WithMany().HasForeignKey(m => m.CategoriaId);
        });
    }
}
