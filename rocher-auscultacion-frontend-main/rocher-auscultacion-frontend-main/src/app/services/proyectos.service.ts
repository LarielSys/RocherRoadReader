import {HttpClient, HttpErrorResponse, HttpHeaders, HttpParams} from '@angular/common/http';
import {inject, Injectable} from '@angular/core';
import {catchError, delay, Observable, of, pipe, tap, throwError} from 'rxjs';
import {environment} from '../../environments/environment.dev';
import {Project, ProjectDAO, ProjectsResponse} from '../interfaces/project.interface';
import { ReportDTO } from '../interfaces/report.interface';

const baseUrl = environment.apiBaseUrl + environment.endpoints.proyectos;

@Injectable({providedIn: 'root'})
export class ProjectService {
  private http = inject(HttpClient);


  getProjects(paramsObj: {
    //state?: string;
    page?: number;
    size?: string;
    sort?: string;
    [key: string]: any;
  }): Observable<ProjectsResponse> {
    let params = new HttpParams();
    Object.entries(paramsObj).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== '') {
        params = params.set(key, value.toString());
      }
    });
    return this.http.get<ProjectsResponse>(baseUrl, {params});
  }

  private handleError<T>() {
    return (error: HttpErrorResponse): Observable<T> => {
      if (error.status === 409 || error.status === 400) {
        return throwError(() => error);
      } else {
        return throwError(() => error);
      }
    };
  }


  createProject(project: ProjectDAO): Observable<Project> {
    return this.http
      .post<Project>(`${baseUrl}`, project)
      .pipe(
        tap(() => console.log('Proyecto creado')),
        catchError(this.handleError<Project>())
      );
  }

  updateProject(id: number, project: ProjectDAO): Observable<Project> {
    return this.http
      .put<Project>(`${baseUrl}/${id}`, project)
      .pipe(
        tap(() => console.log('Proyecto actualizado')),
        catchError(this.handleError<Project>())
      );
  }

  deleteProject(id: number): Observable<void> {
    return this.http
      .delete<void>(`${baseUrl}/${id}`)
      .pipe(
        tap(() => console.log(`Proyecto ${id} eliminado con éxito`)),
        catchError(this.handleError<void>())
      );
  }

  getProjectById(id: number): Observable<Project> {
    return this.http
      .get<Project>(`${baseUrl}/${id}`)
      .pipe(
        tap(() => console.log('Proyecto recuperado')),
        catchError(this.handleError<Project>())
      );
  }

  downloadReport(id: number): Observable<Blob> {
    const url = `${baseUrl}/report/${id}`;
    console.log(id);
    return this.http.get(url, {
      responseType: 'blob',
      headers: new HttpHeaders({
        'Accept': 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
      })
    });
  }

  downloadReportById(reportId: string): Observable<Blob> {
  const url = `${environment.apiBaseUrl}/api/reports/${reportId}/download`; // Ajusta si tienes otro endpoint para descargar por id
  return this.http.get(url, {
    responseType: 'blob',
    headers: new HttpHeaders({
      'Accept': 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
  });
}


  deleteReportFromProject(projectId: number, reportId: string): Observable<void> {
  const url = `${baseUrl}/${projectId}/reports/${reportId}`;
  return this.http.delete<void>(url)
    .pipe(
      tap(() => console.log(`Reporte ${reportId} eliminado del proyecto ${projectId}`)),
      catchError(this.handleError<void>())
    );
  }

  createReportForProject(projectId: number): Observable<ReportDTO> {
    const url = `${baseUrl}/report/${projectId}`;
    return this.http.post<ReportDTO>(url, {})
      .pipe(
        tap(() => console.log(`Reporte creado para proyecto ${projectId}`)),
        catchError(this.handleError<ReportDTO>())
      );
  }

}
