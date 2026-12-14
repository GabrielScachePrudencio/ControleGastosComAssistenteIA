import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { mensagemDeErro } from '../../core/erro-api';

@Component({
  selector: 'app-registro',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './registro.html',
  styleUrl: '../auth.css',
})
export class Registro {
  private auth = inject(AuthService);
  private router = inject(Router);

  // Mesmas regras do RegistroRequest.java
  form = inject(FormBuilder).nonNullable.group({
    nome: ['', [Validators.required, Validators.maxLength(256)]],
    email: ['', [Validators.required, Validators.email]],
    senha: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(72)]],
  });

  carregando = signal(false);
  erro = signal('');

  criar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.carregando.set(true);
    this.erro.set('');

    this.auth.registrar(this.form.getRawValue()).subscribe({
      next: () => this.router.navigate(['/']),
      error: (e: HttpErrorResponse) => {
        // Enquanto o Spring não liberar /error, o "e-mail já cadastrado" chega como 401
        this.erro.set(mensagemDeErro(e, 'Não foi possível criar a conta (e-mail já cadastrado?).'));
        this.carregando.set(false);
      },
    });
  }
}
