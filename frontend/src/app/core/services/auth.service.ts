import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { ApiResponse, LoginResponse, User } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly apiBase = '/api/v1';

  private readonly userSignal = signal<User | null>(null);
  readonly currentUser = this.userSignal.asReadonly();
  readonly isLoggedIn = computed(() => !!this.userSignal() || !!this.getAccessToken());
  readonly isHost = computed(() => this.userSignal()?.roles?.includes('HOTEL_MANAGER') ?? false);

  constructor() {
    if (this.getAccessToken()) {
      this.loadProfile().subscribe({
        error: () => this.clearTokens()
      });
    }
  }

  getAccessToken(): string | null {
    return localStorage.getItem('accessToken');
  }

  login(email: string, password: string): Observable<ApiResponse<LoginResponse>> {
    return this.http
      .post<ApiResponse<LoginResponse>>(`${this.apiBase}/auth/login`, { email, password })
      .pipe(
        tap((res) => {
          localStorage.setItem('accessToken', res.data.accessToken);
          localStorage.setItem('refreshToken', res.data.refreshToken);
          this.loadProfile().subscribe();
        })
      );
  }

  refreshAccessToken(): Observable<ApiResponse<LoginResponse>> {
    const refreshToken = localStorage.getItem('refreshToken');
    if (!refreshToken) {
      this.clearTokens();
      return new Observable<ApiResponse<LoginResponse>>((subscriber) => {
        subscriber.error(new Error('No refresh token'));
      });
    }

    return this.http
      .post<ApiResponse<LoginResponse>>(`${this.apiBase}/auth/refresh`, { refreshToken })
      .pipe(
        tap((res) => {
          localStorage.setItem('accessToken', res.data.accessToken);
          localStorage.setItem('refreshToken', res.data.refreshToken);
        })
      );
  }

  signup(name: string, email: string, password: string): Observable<ApiResponse<User>> {
    return this.http.post<ApiResponse<User>>(`${this.apiBase}/auth/signup`, {
      name,
      email,
      password
    });
  }

  loadProfile(): Observable<ApiResponse<User>> {
    return this.http
      .get<ApiResponse<User>>(`${this.apiBase}/users/profile`)
      .pipe(tap((res) => this.userSignal.set(res.data)));
  }

  becomeHost(): Observable<ApiResponse<User>> {
    return this.http
      .post<ApiResponse<User>>(`${this.apiBase}/users/become-host`, {})
      .pipe(tap((res) => this.userSignal.set(res.data)));
  }

  logout(): void {
    this.clearTokens();
    this.router.navigate(['/']);
  }

  private clearTokens(): void {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('refreshToken');
    this.userSignal.set(null);
  }
}
