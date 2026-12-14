import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

// Interceptor: roda em TODA requisição HTTP. Aqui ele coloca o token no cabeçalho
// Authorization, e se o Spring responder 401 (token vencido/inválido) manda pro login.
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const token = auth.token();

  const requisicao =
    token && !req.url.includes('/auth/')
      ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
      : req;

  return next(requisicao).pipe(
    catchError((erro: HttpErrorResponse) => {
      if (erro.status === 401 && !req.url.includes('/auth/')) {
        auth.sair();
      }
      return throwError(() => erro);
    }),
  );
};
