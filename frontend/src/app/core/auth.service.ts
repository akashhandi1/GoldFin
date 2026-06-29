import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthResponse, UserResponse } from './models';

const TOKEN_KEY = 'goldfin.token';
const REFRESH_KEY = 'goldfin.refresh';
const USER_KEY = 'goldfin.user';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private base = environment.apiUrl + '/auth';

  readonly currentUser = signal<UserResponse | null>(this.loadUser());
  readonly isLoggedIn = computed(() => !!this.currentUser());

  login(username: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.base}/login`, { username, password })
      .pipe(tap((res) => this.persist(res)));
  }

  register(payload: any): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.base}/register`, payload)
      .pipe(tap((res) => this.persist(res)));
  }

  forgotPassword(usernameOrEmail: string) {
    return this.http.post(`${this.base}/forgot-password`, { usernameOrEmail });
  }

  changePassword(currentPassword: string, newPassword: string) {
    return this.http.put(`${this.base}/change-password`, { currentPassword, newPassword });
  }

  updateProfile(payload: any): Observable<UserResponse> {
    return this.http.put<UserResponse>(`${this.base}/profile`, payload)
      .pipe(tap((u) => { this.currentUser.set(u); localStorage.setItem(USER_KEY, JSON.stringify(u)); }));
  }

  get token(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  hasRole(...roles: string[]): boolean {
    const u = this.currentUser();
    return !!u && roles.includes(u.role);
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(REFRESH_KEY);
    localStorage.removeItem(USER_KEY);
    this.currentUser.set(null);
    this.router.navigate(['/login']);
  }

  private persist(res: AuthResponse): void {
    localStorage.setItem(TOKEN_KEY, res.accessToken);
    localStorage.setItem(REFRESH_KEY, res.refreshToken);
    localStorage.setItem(USER_KEY, JSON.stringify(res.user));
    this.currentUser.set(res.user);
  }

  private loadUser(): UserResponse | null {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? JSON.parse(raw) as UserResponse : null;
  }
}
