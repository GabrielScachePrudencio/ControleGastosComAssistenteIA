import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

// Formato do JSON que os backends devolvem (CategoriaResponse.java / CategoriaResponse.cs).
// O ASP.NET converte as propriedades para camelCase, então os nomes batem com o Spring.
export interface Categoria {
  id: number;
  nome: string;
}

// O que vai no corpo do POST (CategoriaRequest.cs)
export interface CategoriaRequest {
  nome: string;
}

@Injectable({ providedIn: 'root' })
export class CategoriaService {
  private http = inject(HttpClient);

  // GET /api/categoria -> proxy -> http://localhost:8080/categoria
  // Devolve só as categorias do usuário logado (o Spring pega o id do token)
  listar(): Observable<Categoria[]> {
    return this.http.get<Categoria[]>('/api/categoria');
  }

  // POST /aspnet/categoria -> proxy -> http://localhost:5180/categoria (servidor ASP.NET)
  // O token vai pelo auth.interceptor.ts; o ASP.NET valida com o mesmo secret do Spring
  adicionar(dados: CategoriaRequest): Observable<Categoria> {
    return this.http.post<Categoria>('/aspnet/categoria', dados);
  }
}
