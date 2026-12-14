import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

// Formato do JSON que o Spring devolve (MovimentacaoResponse.java).
// Java -> TS: Long/BigDecimal viram number; String/LocalDate viram string.
export interface Movimentacao {
  usuario_id: number;
  movimentaca_id: number;
  categoria_nome: string;
  tipoMovimentacao: 'DESPESA' | 'RECEITA';
  descricao: string;
  valor: number;
  dataMovimentacao: string; // ex.: "2026-12-05"
}

// Formato do JSON que o Spring espera receber no POST (MovimentacaoRequest.java).
// Os nomes têm que ser IGUAIS aos do record Java, senão o campo chega null.
export interface MovimentacaoRequest {
  categoriaId: number;
  tipo: Movimentacao['tipoMovimentacao'];
  descricao: string;
  valor: number;
  dataMovimentacao: string; // "yyyy-MM-dd": o Spring converte para LocalDate
}

@Injectable({ providedIn: 'root' })
export class MovimentacaoService {
  private http = inject(HttpClient);

  // GET /api/movimentacoes -> proxy -> http://localhost:8080/movimentacoes
  // O token vai sozinho pelo auth.interceptor.ts
  // Com categoriaId vira /api/movimentacoes?categoriaId=3 (o @RequestParam do controller)
  listar(categoriaId?: number | null): Observable<Movimentacao[]> {
    let params = new HttpParams();
    if (categoriaId) {
      params = params.set('categoriaId', categoriaId);
    }
    return this.http.get<Movimentacao[]>('/api/movimentacoes', { params });
  }

  // POST /api/movimentacoes -> proxy -> http://localhost:8080/movimentacoes
  // O Spring devolve a movimentação criada (MovimentacaoResponse)
  adicionar(dados: MovimentacaoRequest): Observable<Movimentacao> {
    return this.http.post<Movimentacao>('/api/movimentacoes', dados);
  }
}
