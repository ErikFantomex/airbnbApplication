import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <div class="app-shell">
      <header class="navbar">
        <div class="container nav-inner">
          <a routerLink="/" class="brand" (click)="closeMenu()">
            <span class="brand-dot"></span>
            <span>airbnbApp</span>
          </a>

          <button
            type="button"
            class="menu-toggle"
            aria-label="Abrir menú"
            (click)="menuOpen.set(!menuOpen())"
          >
            ☰
          </button>

          <nav class="nav-links" [class.open]="menuOpen()">
            <a routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{ exact: true }" (click)="closeMenu()">
              Explorar
            </a>
            @if (authService.isLoggedIn()) {
              <a routerLink="/my-bookings" routerLinkActive="active" (click)="closeMenu()">
                Mis Reservas
              </a>
              <a routerLink="/host" routerLinkActive="active" (click)="closeMenu()">
                Panel Host
              </a>
              <span class="user-pill">
                {{ authService.currentUser()?.name || 'Usuario' }}
              </span>
              <button type="button" class="btn btn-outline btn-sm" (click)="logout()">
                Salir
              </button>
            } @else {
              <a routerLink="/login" routerLinkActive="active" (click)="closeMenu()">
                Iniciar sesión
              </a>
              <a routerLink="/register" class="btn btn-primary btn-sm" (click)="closeMenu()">
                Regístrate
              </a>
            }
          </nav>
        </div>
      </header>

      <main class="main-content">
        <router-outlet />
      </main>

      <footer class="footer">
        <div class="container footer-inner">
          <span>AirBnb App • Angular 19 + Spring Boot 3.4 + PostgreSQL</span>
          <a href="/api/v1/swagger-ui.html" target="_blank" rel="noopener">API Docs (Swagger)</a>
        </div>
      </footer>
    </div>
  `,
  styles: [`
    .app-shell { min-height: 100vh; display: flex; flex-direction: column; }
    .navbar {
      position: sticky;
      top: 0;
      z-index: 50;
      background: #fff;
      border-bottom: 1px solid var(--border);
    }
    .nav-inner {
      display: flex;
      align-items: center;
      justify-content: space-between;
      height: 68px;
      gap: 16px;
    }
    .brand {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: 700;
      font-size: 1.25rem;
      color: var(--brand);
    }
    .brand-dot {
      width: 12px;
      height: 12px;
      border-radius: 50%;
      background: var(--brand);
      display: inline-block;
    }
    .menu-toggle {
      display: none;
      background: transparent;
      border: 1px solid var(--border);
      border-radius: 8px;
      padding: 6px 10px;
      font-size: 1.2rem;
      cursor: pointer;
    }
    .nav-links {
      display: flex;
      align-items: center;
      gap: 18px;
    }
    .nav-links a {
      font-weight: 500;
      font-size: 0.94rem;
      color: var(--text);
    }
    .nav-links a.active {
      color: var(--brand);
      font-weight: 600;
    }
    .user-pill {
      background: var(--bg-soft);
      border: 1px solid var(--border);
      padding: 5px 12px;
      border-radius: 999px;
      font-size: 0.85rem;
      font-weight: 600;
    }
    .main-content { flex: 1; }
    .footer {
      background: #fff;
      border-top: 1px solid var(--border);
      padding: 18px 0;
      font-size: 0.86rem;
      color: var(--muted);
    }
    .footer-inner {
      display: flex;
      justify-content: space-between;
      align-items: center;
      flex-wrap: wrap;
      gap: 10px;
    }
    .footer-inner a { color: var(--brand); font-weight: 600; }
    @media (max-width: 768px) {
      .menu-toggle { display: inline-flex; }
      .nav-links {
        display: none;
        position: absolute;
        top: 68px;
        left: 0;
        right: 0;
        background: #fff;
        flex-direction: column;
        align-items: flex-start;
        padding: 16px 20px;
        border-bottom: 1px solid var(--border);
        box-shadow: var(--shadow);
      }
      .nav-links.open { display: flex; }
    }
  `]
})
export class AppComponent {
  readonly authService = inject(AuthService);
  menuOpen = signal(false);

  closeMenu(): void {
    this.menuOpen.set(false);
  }

  logout(): void {
    this.closeMenu();
    this.authService.logout();
  }
}
