import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div class="container auth-wrap">
      <div class="card auth-card">
        <h1>Iniciar sesión</h1>
        <p class="subtitle">Accede para reservar alojamientos o administrar tus hoteles.</p>

        @if (error()) {
          <div class="alert alert-error">{{ error() }}</div>
        }

        <form (ngSubmit)="submit()">
          <div class="form-group">
            <label>Correo electrónico</label>
            <input class="form-control" type="email" [(ngModel)]="email" name="email" required />
          </div>
          <div class="form-group">
            <label>Contraseña</label>
            <input class="form-control" type="password" [(ngModel)]="password" name="password" required />
          </div>
          <button class="btn btn-primary full-btn" type="submit" [disabled]="loading()">
            {{ loading() ? 'Entrando...' : 'Entrar' }}
          </button>
        </form>

        <div class="demo-box">
          <h3>Credenciales de prueba (1 clic)</h3>
          <div class="demo-grid">
            <button type="button" class="demo-btn" (click)="fillDemo('guest@airbnb.com', 'Password123!')">
              <strong>Viajero (GUEST)</strong>
              <span>guest&#64;airbnb.com</span>
              <small>Password123!</small>
            </button>
            <button type="button" class="demo-btn" (click)="fillDemo('host@airbnb.com', 'Password123!')">
              <strong>Anfitrión (HOST)</strong>
              <span>host&#64;airbnb.com</span>
              <small>Password123!</small>
            </button>
          </div>
        </div>

        <p class="switch-link">
          ¿No tienes cuenta? <a routerLink="/register">Regístrate aquí</a>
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
    .demo-box {
      margin-top: 22px;
      padding-top: 18px;
      border-top: 1px solid var(--border);
    }
    .demo-box h3 { margin: 0 0 10px; font-size: 0.92rem; color: var(--muted); }
    .demo-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; }
    .demo-btn {
      display: flex;
      flex-direction: column;
      align-items: flex-start;
      gap: 2px;
      padding: 10px;
      border-radius: 10px;
      border: 1px solid var(--border);
      background: var(--bg-soft);
      cursor: pointer;
      font-family: inherit;
      text-align: left;
    }
    .demo-btn:hover { border-color: var(--brand); background: #fff1f2; }
    .demo-btn span { font-size: 0.82rem; color: var(--text); }
    .demo-btn small { font-size: 0.76rem; color: var(--muted); }
    .switch-link { margin: 18px 0 0; text-align: center; font-size: 0.9rem; color: var(--muted); }
    .switch-link a { color: var(--brand); font-weight: 600; }
    @media (max-width: 480px) {
      .demo-grid { grid-template-columns: 1fr; }
    }
  `]
})
export class LoginComponent {
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  email = '';
  password = '';
  loading = signal(false);
  error = signal('');

  fillDemo(email: string, password: string): void {
    this.email = email;
    this.password = password;
    this.submit();
  }

  submit(): void {
    this.loading.set(true);
    this.error.set('');
    this.authService.login(this.email, this.password).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate(['/']);
      },
      error: (err) => {
        this.loading.set(false);
        this.error.set(err.error?.error?.message || 'Credenciales inválidas');
      }
    });
  }
}
