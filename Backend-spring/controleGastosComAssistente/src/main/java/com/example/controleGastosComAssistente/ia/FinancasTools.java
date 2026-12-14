package com.example.controleGastosComAssistente.ia;

import com.example.controleGastosComAssistente.model.TipoMovimentacao;
import com.example.controleGastosComAssistente.model.dto.CategoriaTotal;
import com.example.controleGastosComAssistente.repository.MovimentacaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class FinancasTools {

    private final MovimentacaoRepository repo;

    // o usuarioId vem do token, pelo ToolContext. A IA nunca escolhe o usuário.
    private Long usuario(ToolContext ctx) {
        return (Long) ctx.getContext().get("usuarioId");
    }

    @Tool(description = "Total gasto (despesas) pelo usuário em um mês")
    public BigDecimal totalDespesas(@ToolParam(description = "Mês no formato yyyy-MM") String mes, ToolContext ctx) {
        YearMonth ym = YearMonth.parse(mes);
        return repo.somarPorTipo(usuario(ctx), TipoMovimentacao.DESPESA, ym.atDay(1), ym.plusMonths(1).atDay(1));
    }

    @Tool(description = "Total recebido (receitas) pelo usuário em um mês")
    public BigDecimal totalReceitas(@ToolParam(description = "Mês no formato yyyy-MM") String mes, ToolContext ctx) {
        YearMonth ym = YearMonth.parse(mes);
        return repo.somarPorTipo(usuario(ctx), TipoMovimentacao.RECEITA, ym.atDay(1), ym.plusMonths(1).atDay(1));
    }

    @Tool(description = "Gastos do usuário agrupados por categoria em um mês, do maior para o menor")
    public List<CategoriaTotal> gastosPorCategoria(@ToolParam(description = "Mês no formato yyyy-MM") String mes, ToolContext ctx) {
        YearMonth ym = YearMonth.parse(mes);
        return repo.gastosPorCategoria(usuario(ctx), ym.atDay(1), ym.plusMonths(1).atDay(1));
    }

    @Tool(description = "Total de despesas dos últimos N meses, usado para prever o gasto do próximo mês")
    public Map<String, BigDecimal> historicoDespesas(@ToolParam(description = "Quantidade de meses, ex.: 3") int meses, ToolContext ctx) {
        Map<String, BigDecimal> resultado = new LinkedHashMap<>();
        YearMonth atual = YearMonth.now();
        for (int i = meses; i >= 1; i--) {
            YearMonth ym = atual.minusMonths(i);
            resultado.put(ym.toString(), repo.somarPorTipo(usuario(ctx), TipoMovimentacao.DESPESA, ym.atDay(1), ym.plusMonths(1).atDay(1)));
        }
        return resultado;
    }
}