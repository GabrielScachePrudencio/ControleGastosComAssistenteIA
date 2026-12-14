import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';
import { Chat } from './pages/chat/chat';
import { Inicio } from './pages/inicio/inicio';
import { Login } from './pages/login/login';
import { Registro } from './pages/registro/registro';

// Qual componente aparece em cada URL
export const routes: Routes = [
  { path: 'login', component: Login },
  { path: 'registro', component: Registro },
  { path: '', component: Inicio, canActivate: [authGuard] },
  { path: 'chat', component: Chat, canActivate: [authGuard] },
  { path: '**', redirectTo: '' },
];
