import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

// Formato do que o Spring devolve em /auth/login e /auth/registro (TokenResponse.java)
export interface TokenResponse {
  token: string;
  nome: string;
  email: string;
}

export interface LoginRequest {
  email: string;
  senha: string;
}

export interface RegistroRequest {
  nome: string;
  email: string;
  senha: string;
}

const CHAVE = 'sessao';

// @Injectable: o Angular cria UMA instância deste service e entrega pra quem pedir (inject).
@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);

  // signal = uma "variável observável": quando muda, as telas que usam ela se atualizam sozinhas.
  readonly sessao = signal<TokenResponse | null>(this.lerSessaoSalva());
  readonly logado = computed(() => this.sessao() !== null);

  login(dados: LoginRequest): Observable<TokenResponse> {
    // "/api" vai pro proxy do ng serve, que repassa pra http://localhost:8080/auth/login
    return this.http.post<TokenResponse>('/api/auth/login', dados).pipe(tap((r) => this.salvar(r)));
  }

  registrar(dados: RegistroRequest): Observable<TokenResponse> {
    return this.http.post<TokenResponse>('/api/auth/registro', dados).pipe(tap((r) => this.salvar(r)));
  }

  sair(): void {
    localStorage.removeItem(CHAVE);
    this.sessao.set(null);
    this.router.navigate(['/login']);
  }

  token(): string | null {
    return this.sessao()?.token ?? null;
  }

  private salvar(r: TokenResponse): void {
    localStorage.setItem(CHAVE, JSON.stringify(r));
    this.sessao.set(r);
  }

  private lerSessaoSalva(): TokenResponse | null {
    const texto = localStorage.getItem(CHAVE);
    return texto ? (JSON.parse(texto) as TokenResponse) : null;
  }
}
