import {Component, inject, Inject} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialog, MatDialogModule, MatDialogRef} from '@angular/material/dialog';
import {MatTableModule} from '@angular/material/table';
import {MatButtonModule} from '@angular/material/button';
import {FileMeta} from '../../interfaces/file.meta';
import {CommonModule} from '@angular/common';
import {MatIconModule} from '@angular/material/icon';
import {UploadService} from '../../services/upload.service';
import {ReusableDialogComponent} from '../reusable-dialog-modal/reusable-dialog.component';
import {AuthService} from '../../services/auth.service';
import {Modules} from '../../commons/constants/modules';
import {MatTooltipModule} from '@angular/material/tooltip';
import {HttpResponse} from '@angular/common/http';
import {environment} from '../../../environments/environment.dev';
import { formatDateToGMT6 } from '../../commons/utils';


@Component({
  selector: 'app-files-dialog',
  standalone: true,
  imports: [MatDialogModule, MatTableModule, MatIconModule, MatTooltipModule, MatButtonModule, CommonModule],
  templateUrl: './files-dialog.component.html',
  styleUrl: './files-dialog.component.css'
})
export class FilesDialogComponent {
  private uploadService = inject(UploadService);
  private endpoint = environment.apiBaseUrl + environment.endpoints.medios;

  public statusTranslations: Record<string, string> = {
    INITIATED: 'Inicializado',
    PROCESSING: 'Procesando',
    IN_PROGRESS: 'En proceso',
    COMPLETED: 'Completado',
    FAILED: 'Fallido',
    CANCELLED: 'Cancelado',
  };
  displayed = ['fileName', 'size', 'status', 'percentage', 'totalLines', 'totalImages', 'createdAt', 'action'];
  private dialog = inject(MatDialog);

  private authService = inject(AuthService);

  public canRead = false;
  public canDelete = false;
  private readonly CURRENT_MODULE = Modules.MEDIA_MANAGEMENT_MODULE;

  private loadPrivileges(): void {
    const privileges = this.authService.userPrivileges;
    const modulePrivilege = privileges.find(p => p.module === this.CURRENT_MODULE);
    this.canRead = modulePrivilege?.isReadable ?? false;
    this.canDelete = modulePrivilege?.isDeletable ?? false;
  }


  constructor(
    @Inject(MAT_DIALOG_DATA) public data: FileMeta[],
    private dialogRef: MatDialogRef<FilesDialogComponent>
  ) {
    this.loadPrivileges();
    this.data.sort((a, b) => {
      const aTime = Number(a.createdAt);
      const bTime = Number(b.createdAt);
      return bTime - aTime; 
    });

  }

  fechaCreacionFormateada(fecha: number | string | Date): string {
    return formatDateToGMT6(fecha);
  }

  onDownloadFile(file: FileMeta): void {
    this.uploadService.downloadFile(file);
  }

  onDeleteFile(file: FileMeta): void {
    this.uploadService.deleteFile(file.id).subscribe({
      next: () => {
        // Actualiza la UI, por ejemplo, quitando el archivo de la lista
        this.data = this.data.filter(f => f.id !== file.id);
      },
      error: (err) => {
        console.error('Error al eliminar:', err);
        alert('Error al eliminar el archivo');
      }
    });
  }

  confirmDeleteFile(file: FileMeta): void {
    (document.activeElement as HTMLElement)?.blur();

    const dialogRef = this.dialog.open(ReusableDialogComponent, {
      width: '90%',
      maxWidth: '500px',
      minWidth: '300px',
      autoFocus: false,
      data: {
        title: 'Confirmar eliminación',
        message: `¿Estás seguro de eliminar el archivo "${file.fileName}"?`,
        showConfirmButtons: true,
        cancelText: 'Cancelar',
        confirmText: 'Eliminar',
      },
    });

    dialogRef.afterClosed().subscribe((result: boolean) => {
      if (result === true) {
        this.uploadService.deleteFile(file.id).subscribe({
          next: () => {
            // Actualizar la lista de archivos eliminando el archivo eliminado
            this.data = this.data.filter(f => f.id !== file.id);

            (document.activeElement as HTMLElement)?.blur();
            this.dialog.open(ReusableDialogComponent, {
              width: '90%',
              maxWidth: '500px',
              minWidth: '300px',
              autoFocus: false,
              data: {
                title: 'Archivo eliminado',
                message: 'El archivo fue eliminado exitosamente.',
                buttonText: 'Aceptar',
              },
            });
            this.dialogRef.close(true);
          },
          error: () => {
            (document.activeElement as HTMLElement)?.blur();
            this.dialog.open(ReusableDialogComponent, {
              width: '90%',
              maxWidth: '500px',
              minWidth: '300px',
              autoFocus: false,
              data: {
                title: 'Error',
                message: 'No se pudo eliminar el archivo.',
                buttonText: 'Aceptar',
              },
            });
            this.dialogRef.close(true);
          },
        });
      }
    });
  }


}
