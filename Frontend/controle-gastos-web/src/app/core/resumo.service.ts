import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

// Formato do JSON do ASP.NET (ResumoResponse.cs)
export interface Resumo {
  mes: string;
  totalReceitas: number;
  totalDespesas: number;
  saldo: number;
}

@Injectable({ providedIn: 'root' })
export class ResumoService {
  private http = inject(HttpClient);

  // GET /aspnet/resumo?mes=2026-12 -> proxy -> http://localhost:5180/resumo?mes=2026-12
  // O token vai sozinho pelo auth.interceptor.ts
  buscar(mes: string): Observable<Resumo> {
    return this.http.get<Resumo>('/aspnet/resumo', { params: { mes } });
  }
}
