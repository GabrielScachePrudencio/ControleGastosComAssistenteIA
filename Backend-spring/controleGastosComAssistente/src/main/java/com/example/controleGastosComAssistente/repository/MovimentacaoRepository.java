package com.example.controleGastosComAssistente.repository;


import com.example.controleGastosComAssistente.model.Movimentacao;
import com.example.controleGastosComAssistente.model.TipoMovimentacao;
import com.example.controleGastosComAssistente.model.dto.CategoriaTotal;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {

    List<Movimentacao> findByUsuarioIdAndDataMovimentacaoBetweenOrderByDataMovimentacaoDesc(
            Long usuarioId, LocalDate inicio, LocalDate fim);

    Optional<Movimentacao> findByIdAndUsuarioId(Long id, Long usuarioId);

    List<Movimentacao> findByUsuarioId(Long usuarioId);

    @EntityGraph(attributePaths = "categoria")
    @Query("""
    SELECT m FROM Movimentacao m
    WHERE m.usuario.id = :usuarioId
      AND (:categoriaId IS NULL OR m.categoria.id = :categoriaId)
      AND (:tipo IS NULL OR m.tipo = :tipo)
    ORDER BY m.dataMovimentacao DESC
    """)
    List<Movimentacao> filtrar(@Param("usuarioId") Long usuarioId,
                               @Param("categoriaId") Long categoriaId,
                               @Param("tipo") TipoMovimentacao tipo);

    @Query("""
    SELECT COALESCE(SUM(m.valor), 0) FROM Movimentacao m
    WHERE m.usuario.id = :usuarioId AND m.tipo = :tipo
      AND m.dataMovimentacao >= :inicio AND m.dataMovimentacao < :fim
    """)
    BigDecimal somarPorTipo(Long usuarioId, TipoMovimentacao tipo, LocalDate inicio, LocalDate fim);

    @Query("""
    SELECT new com.example.controleGastosComAssistente.model.dto.CategoriaTotal(m.categoria.nome, SUM(m.valor))
    FROM Movimentacao m
    WHERE m.usuario.id = :usuarioId AND m.tipo = 'DESPESA'
      AND m.dataMovimentacao >= :inicio AND m.dataMovimentacao < :fim
    GROUP BY m.categoria.nome ORDER BY SUM(m.valor) DESC
    """)
    List<CategoriaTotal> gastosPorCategoria(Long usuarioId, LocalDate inicio, LocalDate fim);
}