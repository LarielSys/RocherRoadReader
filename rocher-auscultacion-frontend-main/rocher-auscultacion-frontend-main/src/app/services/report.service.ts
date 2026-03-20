import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import { catchError, tap } from 'rxjs/operators';
import { environment } from '../../environments/environment.dev';
import { ReportDTO } from '../interfaces/report.interface';

const BASE_API = environment.apiBaseUrl;

@Injectable({ providedIn: 'root' })
export class ReportService {
  private http = inject(HttpClient);

  private handleError<T>() {
    return (error: HttpErrorResponse): Observable<T> => {
      console.error('❌ ReportService error:', error);
      return throwError(() => error);
    };
  }

  /**
   * Descarga un reporte por ID
   * @param reportId UUID del reporte
   */
  downloadReport(reportId: string): Observable<Blob> {
    const url = `${BASE_API}/projects/report/download/${reportId}`;
    return this.http.get(url, {
      responseType: 'blob',
      headers: new HttpHeaders({
        'Accept': 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
      }),
    }).pipe(
      tap(() => console.log(`📥 Descargando reporte ${reportId}`)),
      catchError(this.handleError<Blob>())
    );
  }

  /**
   * Elimina un reporte de un proyecto específico
   * @param projectId ID del proyecto
   * @param reportId UUID del reporte
   */
  deleteReportFromProject(projectId: number, reportId: string): Observable<void> {
    const url = `${BASE_API}/projects/${projectId}/reports/${reportId}`;
    return this.http.delete<void>(url).pipe(
      tap(() => console.log(`🗑️ Reporte ${reportId} eliminado del proyecto ${projectId}`)),
      catchError(this.handleError<void>())
    );
  }

  /**
   * Crea un nuevo reporte para un proyecto
   * @param projectId ID del proyecto
   */
  createReportForProject(projectId: number): Observable<ReportDTO> {
    const url = `${BASE_API}/api/projects/report/${projectId}`;
    return this.http.post<ReportDTO>(url, null).pipe(
      tap(() => console.log(`Reporte creado para proyecto ${projectId}`)),
      catchError(this.handleError<ReportDTO>())
    );
  }
}
