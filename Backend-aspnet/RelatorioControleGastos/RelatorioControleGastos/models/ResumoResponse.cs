namespace RelatorioControleGastos.models;

// O que o /resumo devolve em JSON (o equivalente a um record DTO do Spring)
public record ResumoResponse(
    string mes,
    decimal totalReceitas,
    decimal totalDespesas,
    decimal saldo
);
