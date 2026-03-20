import {HttpClient, HttpEvent, HttpEventType, HttpParams} from "@angular/common/http";
import {Injectable} from "@angular/core";
import {Observable, Subscription} from "rxjs";
import {environment} from "../../environments/environment.dev";
import { FileMeta } from "../interfaces/file.meta";

@Injectable({
  providedIn: 'root',
})
export class UploadService {

  private endpoint = environment.apiBaseUrl + environment.endpoints.medios;
  private readonly MAX_ZIP_SIZE = 15 * 1024 * 1024 * 1024; // 15 GB

  constructor(private http: HttpClient) {
  }

  validateFile(file: File): { valid: boolean; message?: string } {
    const extension = file.name.split('.').pop()?.toLowerCase() ?? '';
    const mime = file.type;

    const MAX_ZIP_SIZE = 15 * 1024 ** 3;
    const bytesToGB = (bytes: number) => (bytes / (1024 ** 3)).toFixed(2);

    if (extension !== 'zip') {
      return {valid: false, message: 'El archivo debe ser un archivo .zip'};
    }
    const validMimeTypes = [
      'application/zip',
      'application/x-zip-compressed',
      'application/octet-stream', // algunos ZIP pueden reportar este mime
      'multipart/x-zip',
    ];
    if (!validMimeTypes.includes(mime)) {
      return {valid: false, message: 'El archivo no tiene un formato ZIP válido'};
    }

    // Validar tamaño máximo
    if (file.size > MAX_ZIP_SIZE) {
      return {
        valid: false,
        message: `El archivo ZIP excede el tamaño máximo permitido de 15 GB. Tu archivo tiene ${bytesToGB(file.size)} GB.`,
      };
    }

    return {valid: true};
  }


  /*uploadFile(file: File, clientId: string, projectId: string, onProgress?: (percent: number) => void): Promise<UploadResponse> {
    const params = new HttpParams()
      .set('clientId', clientId)
      .set('projectId', projectId);

    const formData = new FormData();
    formData.append('file', file, file.name);

    return new Promise((resolve, reject) => {
      this.http.post(`${this.endpoint}/upload`, formData, {
        params,
        reportProgress: true,
        observe: 'events',
      }).subscribe({
        next: (event) => {
          if (event.type === HttpEventType.UploadProgress && event.total) {
            const percent = Math.round((event.loaded / event.total) * 100);
            onProgress?.(percent); // <- llamado con el progreso
          }

          if (event.type === HttpEventType.Response) {
            resolve(event.body as UploadResponse);
          }
        },
        next: (event) => {
          // Solo responde cuando sea la respuesta final del backend
          if (event.type === HttpEventType.Response) {
            resolve(event.body as UploadResponse); // ✅ aquí mandas la respuesta JSON completa
          }
        },
        error: (err) => {
          reject({
            ...err,
            error: {message: err?.error?.message || 'Error al subir archivo.'}
          });
        }
      });
    });
  }*/


  deleteFile(id: string): Observable<any> {
    return this.http.delete(`${this.endpoint}/${id}`);
  }

  downloadFile(file: FileMeta): void {
    window.open(`${this.endpoint}/download/${file.uuid}`, '_blank');
  }

  uploadFile(file: File, clientId: string, projectId: string,
    onProgress?: (percent: number) => void
  ): { promise: Promise<UploadResponse>, cancel: () => void } {

    const params = new HttpParams()
      .set('clientId', clientId)
      .set('projectId', projectId);

    const formData = new FormData();
    formData.append('file', file, file.name);

    // Variable para controlar la cancelación
    let cancelled = false;
    let subscription: any = null;

    // Función para cancelar (definida antes de la promesa)
    const cancel = () => {
      cancelled = true;
      if (subscription) {
        subscription.unsubscribe();
      }
    };

    const promise = new Promise<UploadResponse>((resolve, reject) => {
      subscription = this.http.post<HttpEvent<any>>(`${this.endpoint}/upload`, formData, {
        params,
        reportProgress: true,
        observe: 'events',
      }).subscribe({
        next: (event) => {
          // Si ya se canceló, no hacer nada
          if (cancelled) return;

          console.log('Event type:', event.type, event); // Debug

          if (event.type === HttpEventType.UploadProgress) {
            if (event.total) {
              const percent = Math.round((event.loaded / event.total) * 100);
              console.log('Progress:', percent); // Debug
              onProgress?.(percent);
            } else {
              console.warn('event.total is undefined'); // Debug
            }
          }

          if (event.type === HttpEventType.Response) {
            resolve(event.body as any);
          }
        },
        error: (err) => {
          if (!cancelled) {
            console.error('Upload error:', err); // Debug
            reject({
              ...err,
              error: {message: err?.error?.message || 'Error al subir archivo.'}
            });
          } else {
            reject({name: 'HttpErrorResponse', status: 0, message: 'Upload cancelled'});
          }
        }
      });
    });

    return {
      promise,
      cancel
    };
  }
}
