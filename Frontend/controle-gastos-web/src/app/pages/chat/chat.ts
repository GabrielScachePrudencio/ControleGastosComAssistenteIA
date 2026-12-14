import { HttpErrorResponse } from '@angular/common/http';
import { Component, ElementRef, inject, input, signal, viewChild } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ChatService } from '../../core/chat.service';

// Uma "bolha" da conversa. autor diz de que lado ela aparece.
export interface MensagemChat {
  autor: 'usuario' | 'assistente' | 'erro';
  texto: string;
}

@Component({
  selector: 'app-chat',
  imports: [RouterLink], // RouterLink = o routerLink="/" do botão de voltar
  templateUrl: './chat.html',
  styleUrl: './chat.css',
})
export class Chat {
  private chatService = inject(ChatService);

  // input = valor que quem usa o componente passa: <app-chat [painel]="true" />
  // true quando o chat está dentro da tela inicial (sem botão de voltar, ocupa a caixa toda)
  painel = input(false);

  // a conversa toda; por enquanto só existe na tela (o Spring ainda não tem memória)
  mensagens = signal<MensagemChat[]>([
    { autor: 'assistente', texto: 'Olá! Sou seu assistente financeiro. Pergunte alguma coisa.' },
  ]);
  texto = signal('');       // o que está digitado no campo
  enviando = signal(false); // true enquanto espera a IA responder

  // viewChild pega um elemento do HTML marcado com #lista (usado para rolar até o fim)
  private lista = viewChild<ElementRef<HTMLElement>>('lista');

  enviar(): void {
    const mensagem = this.texto().trim();
    if (!mensagem || this.enviando()) return;

    // update recebe a lista atual e devolve uma nova com a mensagem no fim
    this.mensagens.update((lista) => [...lista, { autor: 'usuario', texto: mensagem }]);
    this.texto.set('');
    this.enviando.set(true);
    this.rolarParaFim();

    this.chatService.enviar(mensagem).subscribe({
      next: (r) => {
        this.mensagens.update((lista) => [...lista, { autor: 'assistente', texto: r.resposta }]);
        this.enviando.set(false);
        this.rolarParaFim();
      },
      error: (e: HttpErrorResponse) => {
        this.mensagens.update((lista) => [...lista, { autor: 'erro', texto: this.descreverErro(e) }]);
        this.enviando.set(false);
        this.rolarParaFim();
      },
    });
  }

  // Enter envia; Shift+Enter quebra linha
  aoApertarTecla(evento: KeyboardEvent): void {
    if (evento.key === 'Enter' && !evento.shiftKey) {
      evento.preventDefault();
      this.enviar();
    }
  }

  // Mostra o status HTTP e a mensagem do Spring, para ajudar a achar o problema
  private descreverErro(e: HttpErrorResponse): string {
    if (e.status === 0) return 'Não consegui falar com o Spring (status 0). Ele está rodando na porta 8080?';
    if (e.status === 401) return 'Erro 401: token ausente ou vencido. Faça login de novo.';
    const detalhe = e.error?.message || e.error?.error || e.statusText || 'sem detalhes';
    return `Erro ${e.status}: ${detalhe}`;
  }

  // espera o Angular desenhar a nova bolha e depois rola a lista até o fim
  private rolarParaFim(): void {
    setTimeout(() => {
      const el = this.lista()?.nativeElement;
      if (el) el.scrollTop = el.scrollHeight;
    });
  }
}
