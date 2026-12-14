import { HttpErrorResponse } from '@angular/common/http';

// Transforma o erro do Spring numa frase para mostrar na tela.
export function mensagemDeErro(erro: HttpErrorResponse, padrao401 = 'E-mail ou senha inválidos.'): string {
  if (erro.status === 0) return 'Não consegui falar com o servidor. O Spring está rodando?';
  if (erro.error?.message) return erro.error.message;
  if (erro.status === 401 || erro.status === 403) return padrao401;
  if (erro.status === 409) return 'E-mail já cadastrado.';
  if (erro.status === 400) return 'Confira os campos.';
  return 'Algo deu errado. Tente de novo.';
}
