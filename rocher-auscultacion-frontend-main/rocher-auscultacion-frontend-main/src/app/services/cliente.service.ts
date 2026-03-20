import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import {environment} from '../../environments/environment.dev';
import { ClientResponse } from '../interfaces/client.interface';

const baseUrl = environment.apiBaseUrl + environment.endpoints.clientes;

@Injectable({ providedIn: 'root' })
export class ClienteService {
  private http = inject(HttpClient);
  

  getClients(paramsObj: {
    state?: string;
    page?: number;
    size?: number;
    sort?: string;
    [key: string]: any;
  }): Observable<ClientResponse> {
    let params = new HttpParams();
    Object.entries(paramsObj).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== '') {
        params = params.set(key, value.toString());
      }
    });
    return this.http.get<ClientResponse>(baseUrl, { params });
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