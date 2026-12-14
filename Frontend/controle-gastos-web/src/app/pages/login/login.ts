import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { mensagemDeErro } from '../../core/erro-api';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: '../auth.css',
})
export class Login {
  private auth = inject(AuthService);
  private router = inject(Router);

  // O formulário: cada campo com valor inicial e validações (iguais às do Spring).
  form = inject(FormBuilder).nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    senha: ['', Validators.required],
  });

  carregando = signal(false);
  erro = signal('');

  entrar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched(); // faz as mensagens de erro aparecerem
      return;
    }
    this.carregando.set(true);
    this.erro.set('');

    // subscribe = "manda a requisição e me avisa quando voltar"
    this.auth.login(this.form.getRawValue()).subscribe({
      next: () => this.router.navigate(['/']),
      error: (e: HttpErrorResponse) => {
        this.erro.set(mensagemDeErro(e));
        this.carregando.set(false);
      },
    });
  }
}
