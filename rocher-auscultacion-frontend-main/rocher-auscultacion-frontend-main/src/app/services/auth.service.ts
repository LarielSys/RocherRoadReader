import { computed, inject, Injectable, signal } from '@angular/core';
import { HttpClient, HttpHeaders, HttpErrorResponse } from '@angular/common/http';
import { catchError, map, Observable, of, tap, throwError } from 'rxjs';
import { environment } from '../../environments/environment.dev';
import { UserAuth } from '../interfaces/user.auth.interface';
import { Router } from '@angular/router';
import { Privilege } from '../interfaces/privilege.interface';
import { APP_MODULES } from '../commons/constants/modules';

type AuthStatus = 'checking' | 'authenticated' | 'not-authenticated' | 'blocked';

const baseUrl = environment.apiBaseUrl;
const endpoints = environment.endpoints;

@Injectable({ providedIn: 'root' })
export class AuthService {
  // Estado interno privado
  #authStatus = signal<AuthStatus>('checking');
  #user = signal<UserAuth | null>(null);
  #token = signal<string | null>(localStorage.getItem('token'));

  // Inyección de dependencias
  private http = inject(HttpClient);
  private router = inject(Router);

  // Estado expuesto públicamente
  readonly authStatus = computed(() => this.#authStatus());
  readonly isAuthenticated = computed(() => this.#user() !== null);
  readonly isChecking = computed(() => this.#authStatus() === 'checking');
  readonly user = computed(() => this.#user());
  readonly token = computed(() => this.#token());

  // Recurso reactivo que puede cargar manualmente
  readonly checkStatusResource = createRxResource({
    loader: () => this.checkStatus()
  });


  login(username: string, password: string): Observable<boolean> {
    const basicAuth = btoa(`${username}:${password}`);

    const headers = new HttpHeaders({
      'Authorization': `Basic ${basicAuth}`,
      'Content-Type': 'application/json'
    });
    return this.http.post<UserAuth>(
      `${baseUrl}${endpoints.authLogin}`,
      {},
      {
        headers
      }
    ).pipe(tap(resp => {
      this.handleAuthSuccess(resp);
    }),
      map(() => true),
      catchError((error: unknown) => {
        this.handleAuthError(error);
        return throwError(() => error);
      })
    );
  }

  checkStatus(): Observable<boolean> {
    const token = this.#token();
    if (!token) {
      return of(false);
    }

    return this.http.get<UserAuth>(`${baseUrl}${endpoints.authVerify}`).pipe(
      tap(resp => {
        //console.log('🔍 Respuesta del endpoint /auth/verify:', resp);
        this.handleAuthSuccess(resp);
      }),
      map(() => true),
      catchError((error: unknown) => {
        this.handleAuthError(error);
        return throwError(() => error);
      })
    );
  }

  logout(): void {
    this.#user.set(null);
    this.#token.set(null);
    this.#authStatus.set('not-authenticated');

    localStorage.removeItem('token');
    this.router.navigateByUrl(endpoints.login);
  }

  private handleAuthSuccess(resp: UserAuth): void {
    if (!resp) {
      throw new Error('Respuesta inválida del backend: falta información del usuario');
    }

    const token = resp.token ?? this.#token();
    //const refreshToken = resp.refreshToken;
    if (!token) {
      throw new Error('Token ausente');
    }

    this.#user.set(resp);
    this.#authStatus.set('authenticated');
    this.#token.set(token);
    localStorage.setItem('token', token);
  }


  private handleAuthError(error: unknown): Observable<boolean> {
    if (error instanceof HttpErrorResponse) {
      console.error('Error HTTP:', error.message);
    } else {
      console.error('Error desconocido:', error);
    }

    //console.log('🔍 Respuesta del endpoint /auth/verify: fallo');
    this.logout();
    return of(false);
  }

  get userPrivileges(): Privilege[] {
    return this.#user()?.user?.role?.privileges || [];
  }

  hasReadAccess(module: string): boolean {
    return this.userPrivileges.some(p => p.module === module && p.isReadable);
  }

  hasCreateAccess(module: string): boolean {
    return this.userPrivileges.some(p => p.module === module && p.isCreatable);
  }

  getFirstAccessibleRoute(): string | null {
    const privileges = this.userPrivileges;

    for (const mod of APP_MODULES) {
      const userPrivilege = privileges.find(p => p.module === mod.module);
      if (!userPrivilege) continue;

      for (const r of mod.routes) {
        const hasAccess =
          r.access === 'read' ? userPrivilege.isReadable : userPrivilege.isCreatable;

        if (hasAccess) {
          //console.log(r.route);
          return r.route
        };
      }
    }

    return null;
  }


  getRoleName(): string {
    return this.#user()?.user?.role?.name ?? 'Sin rol';
  }

  /*refreshToken(): Observable<boolean> {
    const refreshToken = localStorage.getItem('refreshToken');
    if (!refreshToken) return of(false);

    return this.http.post<{ token: string }>(
      `${baseUrl}${endpoints.authRefresh}`,
      { refreshToken }
    ).pipe(
      tap(response => {
        const newToken = response.token;
        this.#token.set(newToken);
        localStorage.setItem('token', newToken);
      }),
      map(() => true),
      catchError(error => {
        console.error('Error al refrescar token:', error);
        this.logout();
        return of(false);
      })
    );
  }*/

}


function createRxResource<T>(options: { loader: () => Observable<T> }) {
  const loading = signal(false);
  const data = signal<T | null>(null);
  const error = signal<unknown | null>(null);

  const load = () => {
    loading.set(true);
    options.loader().subscribe({
      next: result => {
        data.set(result);
        error.set(null);
        loading.set(false);
      },
      error: err => {
        data.set(null);
        error.set(err);
        loading.set(false);
      }
    });
  };

  return {
    data: computed(() => data()),
    error: computed(() => error()),
    loading: computed(() => loading()),
    load
  };
}