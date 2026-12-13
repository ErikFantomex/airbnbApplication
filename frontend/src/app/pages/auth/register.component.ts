import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="container auth-wrap">
      <div class="card auth-card">
        <h1>Crear cuenta</h1>
        <p class="subtitle">Regístrate gratis para reservar o convertirte en anfitrión.</p>

        @if (error()) {
          <div class="alert alert-error">{{ error() }}</div>
        }

        <form (ngSubmit)="submit()">
          <div class="form-group">
            <label>Nombre completo</label>
            <input class="form-control" [(ngModel)]="name" name="name" required />
          </div>
          <div class="form-group">
            <label>Correo electrónico</label>
            <input class="form-control" type="email" [(ngModel)]="email" name="email" required />
          </div>
          <div class="form-group">
            <label>Contraseña (mínimo 6 caracteres)</label>
            <input class="form-control" type="password" minlength="6" [(ngModel)]="password" name="password" required />
          </div>
          <button class="btn btn-primary full-btn" type="submit" [disabled]="loading()">
            {{ loading() ? 'Registrando...' : 'Crear cuenta' }}
          </button>
        </form>

        <p class="switch-link">
          ¿Ya tienes cuenta? <a routerLink="/login">Inicia sesión</a>
        </p>
      </div>
    </div>
  `,
  styles: [`
    .auth-wrap { padding: 36px 16px 64px; display: flex; justify-content: center; }
    .auth-card { width: 100%; max-width: 440px; }
    h1 { margin: 0 0 6px; font-size: 1.6rem; }
    .subtitle { margin: 0 0 20px; color: var(--muted); font-size: 0.92rem; }
    .full-btn { width: 100%; margin-top: 6px; }
    .switch-link { margin: 18px 0 0; text-align: center; font-size: 0.9rem; color: var(--muted); }
    .switch-link a { color: var(--brand); font-weight: 600; }
  `]
})
export class RegisterComponent {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  name = '';
  email = '';
  password = '';
  loading = signal(false);
  error = signal('');

  submit(): void {
    this.loading.set(true);
    this.error.set('');
    this.authService.signup(this.name, this.email, this.password).subscribe({
      next: () => {
        this.authService.login(this.email, this.password).subscribe({
          next: () => {
            this.loading.set(false);
            this.router.navigate(['/']);
          },
          error: () => {
            this.loading.set(false);
            this.router.navigate(['/login']);
          }
        });
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(err.error?.error?.message || 'Error al registrar usuario');
      }
    });
  }
}
