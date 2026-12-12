package com.example.controleGastosComAssistente.repository;


import com.example.controleGastosComAssistente.model.Movimentacao;
import com.example.controleGastosComAssistente.model.TipoMovimentacao;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
}