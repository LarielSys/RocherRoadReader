import { ProjectService } from './../../services/proyectos.service';
import { Component, Inject, inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef, MatDialogModule, MatDialog } from '@angular/material/dialog';
import { MatTableModule } from '@angular/material/table';
import { MatButtonModule } from '@angular/material/button';
import { CommonModule } from '@angular/common';
import { MatIconModule } from '@angular/material/icon';
import { ReportDTO } from '../../interfaces/report.interface';
import { AuthService } from '../../services/auth.service';
import { Modules } from '../../commons/constants/modules';
import { ReusableDialogComponent } from '../reusable-dialog-modal/reusable-dialog.component';
import { ReportService } from '../../services/report.service';
import { Project } from '../../interfaces/project.interface';
import { MatTooltipModule } from '@angular/material/tooltip';


@Component({
  selector: 'app-reports-dialog',
  standalone: true,
  imports: [CommonModule, MatDialogModule, MatTableModule, MatButtonModule, MatIconModule, MatTooltipModule],
  templateUrl: './reports-modal.component.html',
  styleUrl: './reports-modal.component.css'
})
export class ReportsModalComponent {

  displayedColumns = ['fileName', 'version', 'status', 'fileSize', 'createdAt', 'actions'];
  private dialog = inject(MatDialog);
    private authService = inject(AuthService);
  
    private reportService = inject(ReportService);
    public canRead = false;
    public canDelete = false;
    private readonly CURRENT_MODULE = Modules.REPORTS_MANAGEMENT_MODULE;
  
    private loadPrivileges(): void {
    const privileges = this.authService.userPrivileges;
    const modulePrivilege = privileges.find(p => p.module === this.CURRENT_MODULE);
    this.canRead = modulePrivilege?.isReadable ?? false;
    this.canDelete = modulePrivilege?.isDeletable ?? false;
    }
  
    public statusTranslations: Record<string, string> = {
      INITIATED: 'Inicializado',
      PROCESSING: 'Procesando',
      IN_PROGRESS: 'En proceso',
      COMPLETED: 'Completado',
      FAILED: 'Fallido',
      CANCELLED: 'Cancelado',
    };
    
    constructor(
      @Inject(MAT_DIALOG_DATA) public data: Project,
      private dialogRef: MatDialogRef<ReportsModalComponent> 
    ) { this.loadPrivileges();this.data.reports.sort((a, b) => a.version - b.version);}

    onDownloadFile(report: ReportDTO): void {
        this.reportService.downloadReport(report.id).subscribe({
          next: (blob: Blob | MediaSource) => {
            const url = window.URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = report.fileName || 'reporte.xlsx';
            a.click();
            window.URL.revokeObjectURL(url);
          },
          error: (err: any) => {
            console.error('Error al descargar archivo:', err);
            alert('Error al descargar el archivo');
          }
        });
      }

    onDeleteFile(report: ReportDTO): void {
      this.reportService.deleteReportFromProject(this.data.id, report.id).subscribe({
          next: () => {
            // Actualiza la UI, por ejemplo, quitando el archivo de la lista
            this.data.reports = this.data.reports.filter(f => f.id !== report.id);
          },
          error: (err) => {
            console.error('Error al eliminar:', err);
            alert('Error al eliminar el reporte');
          }
        });
      }

    confirmDeleteFile(report: ReportDTO): void {
      (document.activeElement as HTMLElement)?.blur();
    
      const dialogRef = this.dialog.open(ReusableDialogComponent, {
        width: '90%',
        maxWidth: '500px',
        minWidth: '300px',
        autoFocus: false,
        data: {
          title: 'Confirmar eliminación',
          message: `¿Estás seguro de eliminar el reporte "${report.fileName}"?`,
          showConfirmButtons: true,
          cancelText: 'Cancelar',
          confirmText: 'Eliminar',
        },
      });
    
      dialogRef.afterClosed().subscribe((result: boolean) => {
        if (result === true) {
          this.reportService.deleteReportFromProject(this.data.id, report.id).subscribe({
            next: () => {
              // Actualizar la lista de archivos eliminando el archivo eliminado
              this.data.reports = this.data.reports.filter(f => f.id !== report.id);
    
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
