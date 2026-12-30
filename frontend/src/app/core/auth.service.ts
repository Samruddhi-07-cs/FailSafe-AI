import { computed, inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

import { environment } from '../../environments/environment';
import { AuthResponse, UserProfile } from './models';

const tokenKey = 'failsafe.accessToken';
const userKey = 'failsafe.user';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly currentUser = signal<UserProfile | null>(this.readUser());
  private readonly accessToken = signal<string | null>(sessionStorage.getItem(tokenKey));

  readonly user = this.currentUser.asReadonly();
  readonly isAuthenticated = computed(() => Boolean(this.accessToken()));

  login(email: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${environment.apiBaseUrl}/auth/login`, { email, password }).pipe(
      tap((response) => {
        sessionStorage.setItem(tokenKey, response.accessToken);
        sessionStorage.setItem(userKey, JSON.stringify(response.user));
        this.accessToken.set(response.accessToken);
        this.currentUser.set(response.user);
      }),
    );
  }

  register(fullName: string, email: string, password: string): Observable<UserProfile> {
    return this.http.post<UserProfile>(`${environment.apiBaseUrl}/auth/register`, {
      fullName,
      email,
      password,
    });
  }

  getToken(): string | null {
    return this.accessToken();
  }

  logout(): void {
    sessionStorage.removeItem(tokenKey);
    sessionStorage.removeItem(userKey);
    this.accessToken.set(null);
    this.currentUser.set(null);
    void this.router.navigate(['/']);
  }

  private readUser(): UserProfile | null {
    const stored = sessionStorage.getItem(userKey);
    if (!stored) return null;

    try {
      return JSON.parse(stored) as UserProfile;
    } catch {
      sessionStorage.removeItem(userKey);
      sessionStorage.removeItem(tokenKey);
      return null;
    }
  }
}
