import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

// Mesmo formato dos records do Spring: ChatRequest(String mensagem) e ChatResponse(String resposta)
export interface ChatRequest {
  mensagem: string;
}

export interface ChatResponse {
  resposta: string;
}

@Injectable({ providedIn: 'root' })
export class ChatService {
  private http = inject(HttpClient);

  // POST /api/chat -> proxy -> http://localhost:8080/chat
  // O token vai sozinho pelo auth.interceptor.ts
  enviar(mensagem: string): Observable<ChatResponse> {
    return this.http.post<ChatResponse>('/api/chat', { mensagem } satisfies ChatRequest);
  }
}
