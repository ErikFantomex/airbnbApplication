import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;
  let http: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([])),
        provideHttpClientTesting()
      ]
    });
    service = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('stores access and refresh tokens after login', () => {
    service.login('guest@airbnb.com', 'Password123!').subscribe();

    const request = http.expectOne('/api/v1/auth/login');
    expect(request.request.body).toEqual({
      email: 'guest@airbnb.com',
      password: 'Password123!'
    });
    request.flush({
      timeStamp: '2026-12-13',
      data: { accessToken: 'access', refreshToken: 'refresh' },
      error: null
    });

    expect(localStorage.getItem('accessToken')).toBe('access');
    expect(localStorage.getItem('refreshToken')).toBe('refresh');

    const profileRequest = http.expectOne('/api/v1/users/profile');
    profileRequest.flush({
      timeStamp: '2026-12-13',
      data: {
        id: 1,
        email: 'guest@airbnb.com',
        name: 'Ana',
        roles: ['GUEST']
      },
      error: null
    });
  });

  it('refreshes the access token using the refresh token', () => {
    localStorage.setItem('refreshToken', 'refresh');

    service.refreshAccessToken().subscribe();

    const request = http.expectOne('/api/v1/auth/refresh');
    expect(request.request.body).toEqual({ refreshToken: 'refresh' });
    request.flush({
      timeStamp: '2026-12-13',
      data: { accessToken: 'new-access', refreshToken: 'refresh' },
      error: null
    });

    expect(localStorage.getItem('accessToken')).toBe('new-access');
  });

  it('clears tokens on logout', () => {
    localStorage.setItem('accessToken', 'access');
    localStorage.setItem('refreshToken', 'refresh');

    service.logout();

    expect(localStorage.getItem('accessToken')).toBeNull();
    expect(localStorage.getItem('refreshToken')).toBeNull();
  });
});
