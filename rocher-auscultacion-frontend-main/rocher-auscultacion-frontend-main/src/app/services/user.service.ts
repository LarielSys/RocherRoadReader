import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { UserAuth } from '../interfaces/user.auth.interface';
import { catchError, delay, Observable, of, pipe, tap, throwError } from 'rxjs';
import { environment } from '../../environments/environment.dev';
import { UpdateUser, UpdateUserWithOptionalPassword, UserDTO, UsersResponse } from '../interfaces/user.interface';

const baseUrl = environment.apiBaseUrl + environment.endpoints.usuarios;

@Injectable({ providedIn: 'root' })
export class UserService {
  private http = inject(HttpClient);


  getUsers(paramsObj: {
    state?: string;
    page?: number;
    size?: number;
    sort?: string;
    [key: string]: any;
  }): Observable<UsersResponse> {
    let params = new HttpParams();
    Object.entries(paramsObj).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== '') {
        params = params.set(key, value.toString());
      }
    });

    return this.http.get<UsersResponse>(baseUrl, { params });
  }

  createUser(user: UserDTO): Observable<any> {
    return this.http
      .post(`${baseUrl}`, user)
      .pipe(
        tap(() => console.log('Usuario creado')),
        catchError(this.handleError)
      );
  }
  updateUser(user: UpdateUserWithOptionalPassword): Observable<any> {
    return this.http
      .put(`${baseUrl}`, user)
      .pipe(
        tap(() => console.log('Usuario actualizado')),
        catchError(this.handleError)
      );
  }

  deleteUser(id: number): Observable<any> {
    return this.http
      .delete(`${baseUrl}/${id}`)
      .pipe(
        tap(() => console.log('Usuario eliminado')),
        catchError(this.handleError)
      );
  }

  private handleError(error: HttpErrorResponse) {
    if (error.status === 409) {
      // Retorna el error completo con el mensaje original del backend
      return throwError(() => error);
    } else if (error.status === 400) {
      return throwError(() => error);
    } else {
      return throwError(() => error);
    }
  }


}