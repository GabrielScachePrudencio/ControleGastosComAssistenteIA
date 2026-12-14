import { CurrencyPipe, DatePipe, PercentPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, effect, inject, signal } from '@angular/core';
import { AuthService } from '../../core/auth.service';
import { Chat } from '../chat/chat';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Categoria, CategoriaService } from '../../core/categoria.service';
import { mensagemDeErro } from '../../core/erro-api';
import { Movimentacao, MovimentacaoRequest, MovimentacaoService } from '../../core/movimentacao.service';
import { Resumo, ResumoService } from '../../core/resumo.service';

// Cores das categorias no gráfico e na lista (a ordem é a da lista, do maior gasto pro menor)
const CORES = ['#FF7A1A', '#5B6CFF', '#2BD47D', '#E84AA8', '#8B5CF6', '#22C3E6', '#F5C518', '#FF5A5A'];

const NOMES_MESES = [
  'Janeiro', 'Fevereiro', 'Março', 'Abril', 'Maio', 'Junho',
  'Julho', 'Agosto', 'Setembro', 'Outubro', 'Novembro', 'Dezembro',
];

// Gráfico de rosca: um círculo SVG de raio 80; cada fatia é um pedaço do contorno
const RAIO = 80;
const CIRCUNFERENCIA = 2 * Math.PI * RAIO;
const ESPACO_ENTRE_FATIAS = 7;

export interface GastoCategoria {
  nome: string;
  total: number;
  percentual: number; // 0 a 1
  cor: string;
}

@Component({
  selector: 'app-inicio',
  imports: [CurrencyPipe, DatePipe, PercentPipe, ReactiveFormsModule, Chat], // "pipes" que formatam valor e data no HTML
  templateUrl: './inicio.html',
  styleUrl: './inicio.css',
})
export class Inicio {
  protected auth = inject(AuthService);
  private movService = inject(MovimentacaoService);
  private categoriaService = inject(CategoriaService);
  private resumoService = inject(ResumoService);

  // totais do mês calculados pelo ASP.NET (GET /resumo)
  resumo = signal<Resumo | null>(null);

  protected readonly raio = RAIO;
  protected readonly circunferencia = CIRCUNFERENCIA;

  // Os nomes dos campos seguem o MovimentacaoRequest, assim getRawValue() já sai no formato do POST
  formMovimentacao = inject(FormBuilder).nonNullable.group({
    categoriaId: [0, [Validators.required, Validators.min(1)]],
    tipo: ['DESPESA' as MovimentacaoRequest['tipo'], Validators.required],
    descricao: ['', [Validators.required, Validators.maxLength(200)]],
    valor: [0, [Validators.required, Validators.min(0.01)]],
    dataMovimentacao: [this.hoje(), Validators.required], // yyyy-MM-dd
  });

  movimentacoes = signal<Movimentacao[]>([]);
  carregando = signal(true);
  erro = signal('');
  erroMov = signal('');

  categorias = signal<Categoria[]>([]);
  // categoria escolhida no filtro do início; null = todas
  categoriaFiltro = signal<number | null>(null);

  // mês escolhido no seletor do topo, no formato yyyy-MM
  mes = signal(this.hoje().substring(0, 7));

  // meses que aparecem no seletor: o mês atual + todo mês que tem movimentação, do mais novo pro mais antigo
  mesesDisponiveis = computed(() => {
    const meses = new Set([this.hoje().substring(0, 7)]);
    this.movimentacoes().forEach((m) => meses.add(m.dataMovimentacao.substring(0, 7)));
    return [...meses].sort().reverse();
  });

  nomeMes = computed(() => this.rotuloMes(this.mes()));

  // só as movimentações do mês escolhido; tudo abaixo é calculado a partir daqui
  movsDoMes = computed(() =>
    this.movimentacoes().filter((m) => m.dataMovimentacao.startsWith(this.mes())),
  );

  // computed = valor calculado a partir de outros signals; recalcula sozinho quando a lista muda
  totalReceitas = computed(() => this.resumo()?.totalReceitas ?? 0);
  totalDespesas = computed(() => this.resumo()?.totalDespesas ?? 0);
  saldo = computed(() => this.resumo()?.saldo ?? 0);

  // despesas do mês agrupadas por categoria, do maior gasto pro menor
  gastosPorCategoria = computed<GastoCategoria[]>(() => {
    const porNome = new Map<string, number>();
    for (const m of this.movsDoMes()) {
      if (m.tipoMovimentacao !== 'DESPESA') continue;
      porNome.set(m.categoria_nome, (porNome.get(m.categoria_nome) ?? 0) + m.valor);
    }
    const total = [...porNome.values()].reduce((a, b) => a + b, 0);
    return [...porNome.entries()]
      .sort((a, b) => b[1] - a[1])
      .map(([nome, valor], i) => ({
        nome,
        total: valor,
        percentual: total ? valor / total : 0,
        cor: CORES[i % CORES.length],
      }));
  });

  // cada fatia do gráfico: quanto do contorno ela pinta (tamanho) e onde começa (inicio)
  fatias = computed(() => {
    const gastos = this.gastosPorCategoria();
    const espaco = gastos.length > 1 ? ESPACO_ENTRE_FATIAS : 0;
    let inicio = 0;
    return gastos.map((g) => {
      const tamanho = g.percentual * CIRCUNFERENCIA;
      const fatia = { cor: g.cor, tamanho: Math.max(tamanho - espaco, 0.5), inicio };
      inicio += tamanho;
      return fatia;
    });
  });

  // controla se o modal de nova movimentação está visível
  modalAberto = signal(false);

  // ---------- Nova categoria (vai para o servidor ASP.NET) ----------
  formCategoria = inject(FormBuilder).nonNullable.group({
    nome: ['', [Validators.required, Validators.maxLength(80)]], // 80 = tamanho da coluna no banco
  });
  modalCategoriaAberto = signal(false);
  salvandoCategoria = signal(false);
  erroCategoria = signal('');

  salvando = signal(false);

  constructor() {
    // Roda quando a tela é criada: busca categorias e movimentações no Spring
    this.categoriaService.listar().subscribe({
      next: (lista) => this.categorias.set(lista),
      error: (e: HttpErrorResponse) => this.erro.set(mensagemDeErro(e)),
    });
    this.carregarMovimentacoes();

    // effect: roda agora e de novo toda vez que o signal mes() mudar (trocou o mês -> busca o resumo de novo)
    effect(() => this.carregarResumo(this.mes()));
  }

  adicionarNovaMovimentacao(): void {
    this.formMovimentacao.reset({ dataMovimentacao: this.hoje() });
    this.erroMov.set('');
    this.modalAberto.set(true);
  }

  fecharModal(): void {
    this.modalAberto.set(false);
  }

  salvarMovimentacao(): void {
    if (this.formMovimentacao.invalid) {
      this.formMovimentacao.markAllAsTouched();
      return;
    }

    this.erroMov.set('');
    this.salvando.set(true);

    const dados: MovimentacaoRequest = this.formMovimentacao.getRawValue();

    this.movService.adicionar(dados).subscribe({
      next: () => {
        // busca a lista de novo respeitando o filtro atual
        // (se a nova for de outra categoria, ela não deve aparecer)
        this.carregarMovimentacoes();
        this.carregarResumo(this.mes());
        this.salvando.set(false);
        this.fecharModal();
      },
      error: (e: HttpErrorResponse) => {
        this.erroMov.set(mensagemDeErro(e));
        this.salvando.set(false);
      },
    });
  }

  abrirModalCategoria(): void {
    this.formCategoria.reset();
    this.erroCategoria.set('');
    this.modalCategoriaAberto.set(true);
  }

  fecharModalCategoria(): void {
    this.modalCategoriaAberto.set(false);
  }

  salvarCategoria(): void {
    const nome = this.formCategoria.getRawValue().nome.trim();
    if (this.formCategoria.invalid || !nome) {
      this.formCategoria.markAllAsTouched();
      return;
    }

    this.erroCategoria.set('');
    this.salvandoCategoria.set(true);

    this.categoriaService.adicionar({ nome }).subscribe({
      next: (nova) => {
        // entra na lista em ordem alfabética; os <select> de categoria atualizam sozinhos
        this.categorias.update((lista) =>
          [...lista, nova].sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR')),
        );
        // se o modal de movimentação estiver aberto, já deixa a nova selecionada
        if (this.modalAberto()) {
          this.formMovimentacao.controls.categoriaId.setValue(nova.id);
        }
        this.salvandoCategoria.set(false);
        this.fecharModalCategoria();
      },
      error: (e: HttpErrorResponse) => {
        this.erroCategoria.set(mensagemDeErro(e));
        this.salvandoCategoria.set(false);
      },
    });
  }

  // chamado pelo <select> de filtro; o value do <select> sempre chega como texto
  filtrarPorCategoria(valor: string): void {
    this.categoriaFiltro.set(valor ? Number(valor) : null);
    this.carregarMovimentacoes();
  }

  // "2026-12" -> "Dezembro 2026" (montado na mão para não sofrer com fuso horário)
  rotuloMes(mes: string): string {
    const [ano, numero] = mes.split('-');
    return `${NOMES_MESES[Number(numero) - 1]} ${ano}`;
  }

  // 24000 -> "24 mil", para caber no meio do gráfico
  valorCurto(valor: number): string {
    if (valor >= 1_000_000) return `${(valor / 1_000_000).toLocaleString('pt-BR', { maximumFractionDigits: 1 })} mi`;
    if (valor >= 1_000) return `${(valor / 1_000).toLocaleString('pt-BR', { maximumFractionDigits: 1 })} mil`;
    return valor.toLocaleString('pt-BR', { maximumFractionDigits: 0 });
  }

  private carregarResumo(mes: string): void {
    this.resumoService.buscar(mes).subscribe({
      next: (r) => this.resumo.set(r),
      error: (e: HttpErrorResponse) => this.erro.set(mensagemDeErro(e)),
    });
  }

  private carregarMovimentacoes(): void {
    this.carregando.set(true);
    this.erro.set('');
    this.movService.listar(this.categoriaFiltro()).subscribe({
      next: (lista) => {
        this.movimentacoes.set(lista);
        this.carregando.set(false);
      },
      error: (e: HttpErrorResponse) => {
        this.erro.set(mensagemDeErro(e));
        this.carregando.set(false);
      },
    });
  }

  // data de hoje no formato yyyy-MM-dd (o que o <input type="date"> e o LocalDate usam), no fuso local
  private hoje(): string {
    const d = new Date();
    const mes = String(d.getMonth() + 1).padStart(2, '0');
    const dia = String(d.getDate()).padStart(2, '0');
    return `${d.getFullYear()}-${mes}-${dia}`;
  }
}
