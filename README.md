🚀 Projeto pessoal: Controle de Gastos com Assistente de IA

Nas últimas semanas construí do zero um app de finanças pessoais com um assistente de IA que conversa com o usuário e consulta os dados reais dele.

Arquitetura (microsserviços):
🔹 Spring Boot 4 (Java): autenticação com JWT, cadastro de categorias e movimentações (receitas/despesas), MySQL com JPA, DTOs e consultas JPQL com filtros por mês, categoria e tipo.
🔹 ASP.NET Core (C#): serviço de relatórios com EF Core, validando o mesmo JWT do Spring, que entrega o resumo mensal (receitas, gastos e saldo).
🔹 Angular: dashboard com o chat no centro, gráficos e categorias de um lado, totais e movimentações do outro, responsivo.

O assistente de IA 🤖
🔹 Spring AI + Ollama rodando o modelo Qwen 2.5 (7B) localmente na GPU, sem custo de API.
🔹 Tool calling: a IA não acessa o banco. Ela pede funções como "total gasto no mês", "receitas do mês" e "gastos por categoria", e o backend executa só com o usuário do token, garantindo isolamento dos dados.
🔹 Perguntas como "quanto gastei esse mês?" voltam com o valor real do banco.

Próximos passos: ferramentas de escrita com confirmação ("lance um gasto de R$ 25 com cinema"), previsão de gastos do próximo mês, memória de conversa e de longo prazo do usuário, Docker e deploy na AWS (EC2 + RDS).

Aprendizados: integração entre Java e .NET com um JWT compartilhado, segurança em aplicações com LLM e como fazer uma IA trabalhar com dados reais sem inventar números.

#Java #SpringBoot #SpringAI #DotNet #Angular #IA #LLM #Ollama #MySQL #DesenvolvimentoDeSoftware

<img width="1863" height="935" alt="image" src="https://github.com/user-attachments/assets/4be82392-5bb2-4633-bc81-919da77fb6e1" />
