import {Component, ElementRef, OnInit, ViewChild, inject} from '@angular/core';
import {FormControl, FormGroup, ReactiveFormsModule} from '@angular/forms';
import {CommonModule} from '@angular/common';
import {ProjectService} from '../../services/proyectos.service';
import {Project, ProjectDAO, ProjectsResponse} from '../../interfaces/project.interface';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatSelectModule} from '@angular/material/select';
import {MatInputModule} from '@angular/material/input';
import {MatButtonModule} from '@angular/material/button';
import {MatIconModule} from '@angular/material/icon';
import {AuthService} from '../../services/auth.service';
import {Modules} from '../../commons/constants/modules';
import {MatTooltipModule} from '@angular/material/tooltip';
import {MatDialog, MatDialogModule} from '@angular/material/dialog';
import {MatTableModule} from '@angular/material/table';
import {GenerarProyectoComponent} from '../generar-proyecto/generar-proyecto.component';
import {ReusableDialogComponent} from '../reusable-dialog-modal/reusable-dialog.component';
import {ClienteService} from '../../services/cliente.service';
import {Client} from '../../interfaces/client.interface';
import {debounceTime, distinctUntilChanged} from 'rxjs';
import {PAGE_SIZE_OPTIONS} from '../../commons/constants/options';
import {PaginacionComponent} from '../paginacion/paginacion.component';
import {FileMeta} from '../../interfaces/file.meta';
import {FilesDialogComponent} from '../files-dialog/files-dialog.component';
import {MatBadgeModule} from '@angular/material/badge';
import {saveAs} from 'file-saver';
import { ReportDTO } from '../../interfaces/report.interface';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ReportsModalComponent } from '../reports-modal/reports-modal.component';

@Component({
  selector: "app-proyectos",
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatSelectModule,
    MatInputModule,
    MatButtonModule,
    MatTableModule,
    MatIconModule,
    MatTooltipModule,
    MatDialogModule,
    MatBadgeModule,
    GenerarProyectoComponent,
    PaginacionComponent,
    MatProgressSpinnerModule
  ],
  templateUrl: "./consulta-proyectos.component.html",
  styleUrl: "./consulta-proyectos.component.css",
})
export class ConsultaProyectosComponent implements OnInit {

  private readonly CURRENT_MODULE = Modules.PROJECTS_MANAGEMENT_MODULE;

  private dialog = inject(MatDialog);
  @ViewChild("formSection") formSection!: ElementRef;

  public canRead = false;
  public canCreate = false;
  public canUpdate = false;
  public canDelete = false;
  public loadingProjects = new Set<number>();

  private projectService = inject(ProjectService);
  private authService = inject(AuthService);
  private clientService = inject(ClienteService);

  projects: Project[] = [];
  public pageSize = '10';
  public sortDirection: "asc" | "desc" = "asc";
  private sortField = "id";
  public currentPage = 0;
  public totalPages = 0;
  public pageSizeControl = new FormControl('5');
  public readonly pageSizeOptions = PAGE_SIZE_OPTIONS;

  selectedProject: Project | null = null;
  showEditForm: boolean = false;
  clients: Client[] = [];
  filterKeyOptions = [
    {value: "clientId", label: "Cliente"},
    {value: "work", label: "Obra"},
    {value: "section", label: "Tramo"},
    {value: "highwayRoad", label: "Carretera"},
    {value: "inspectionType", label: "Tipo de Inspección"},
    {value: "direction", label: "Cuerpo/Sentido"}
  ];

  searchForm = new FormGroup({
    filterKey: new FormControl(""),
    filterValue: new FormControl(""),
  });

  onEdit(project: Project) {
    this.selectedProject = project;
    this.showEditForm = true;
    setTimeout(() => {
      window.scrollTo({top: 0, behavior: "smooth"});
    }, 0);
  }

  onDownloadReport(project: Project) {
    
    this.projectService.downloadReport(project.id).subscribe({
      next: (data: Blob) => {
        console.log(project.id);
        // Create a blob URL for the file
        const blob = new Blob([data], {
          type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
        });

        // Use file-saver to save the file
        saveAs(blob, `report_${project.id}.xlsx`);

        console.log('Reporte generado');
      },
      error: (err) => {
        console.error('Error al generar reporte del proyecto:', err);
      }
    });
  }

  onGenerateReport(projectId: number): void {
    this.projectService.getProjectById(projectId).subscribe((project) => {
    const uploading = project.files?.some(file => file.status !== 'COMPLETED');

    if (uploading) {
      this.dialog.open(ReusableDialogComponent, {
        data: {
          title: 'Archivo en proceso de subida',
          message: 'Debes esperar a que el archivo ZIP termine de subirse antes de generar el reporte.',
          buttonText: 'Aceptar',
        },
      });
      return;
    }

    // Continúa si no hay archivos en subida
    this.loadingProjects.add(projectId);

    this.projectService.createReportForProject(projectId).subscribe({
      next: (report) => {
        this.loadingProjects.delete(projectId);
        this.dialog.open(ReusableDialogComponent, {
          data: {
            title: '¡Reporte generado!',
            message: `El reporte "${report.fileName}" ha sido creado exitosamente.`,
            buttonText: 'Aceptar',
          },
        });
        this.loadProjects(); 
      },
      error: (error) => {
        this.loadingProjects.delete(projectId);
        (document.activeElement as HTMLElement)?.blur();

        const backendMessage = error?.error?.error || error?.error?.message;

        if (error.status === 409) {
          this.dialog.open(ReusableDialogComponent, {
            data: {
              title: 'Reporte ya existente',
              message: 'Ya existe un reporte con los mismos datos. No se generó uno nuevo.',
              buttonText: 'Aceptar',
            },
          });
        } else {
          this.dialog.open(ReusableDialogComponent, {
            data: {
              title: 'Error al generar el reporte',
              message: backendMessage || 'Ocurrió un error inesperado. Asegúrate de que el archivo ZIP contenga un archivo .txt válido con coordenadas.',
              buttonText: 'Aceptar',
            },
          });
        }
      }
    });
  });
}



    openReportsModal1(reports: ReportDTO[]): void {
      (document.activeElement as HTMLElement)?.blur();

      this.dialog.open(ReportsModalComponent, {
        width: '90%',
        maxWidth: '800px',
        data: reports,
        autoFocus: false
      });
    }

    openReportsModal(projectId: number): void {
    (document.activeElement as HTMLElement)?.blur();

    this.projectService.getProjectById(projectId).subscribe({
      next: (project: Project) => {
        /*if (!project.files?.length) {
          console.log('No hay archivos para mostrar');
          return;
        }*/

        const dialogRef = this.dialog.open(ReportsModalComponent, {
          data: project,
          autoFocus: false,
        });
        dialogRef.afterClosed().subscribe((shouldRefresh: boolean) => {
          if (shouldRefresh) {
            this.loadProjects(); 
          }
        });
      },
      error: (err) => {
        console.error('Error al actualizar archivos del proyecto:', err);
      },
    });
  }


    isLoading(projectId: number): boolean {
      return this.loadingProjects.has(projectId);
    }

  onEditCancel() {
    this.selectedProject = null;
    this.showEditForm = false;
  }

  openMedidasModal(medidas: string) {
    (document.activeElement as HTMLElement)?.blur();
    this.dialog.open(ReusableDialogComponent, {
      data: {
        title: "Medidas a Evaluar",
        message: medidas,
        buttonText: "Cerrar",
      },
    });
  }

  openFilesModal(projectId: number): void {
    
    (document.activeElement as HTMLElement)?.blur();

    this.projectService.getProjectById(projectId).subscribe({
      
      next: (updatedProject: Project) => {
        if (!updatedProject.files?.length) {
          console.log('No hay archivos para mostrar');
          return;
        }
        
        const dialogRef = this.dialog.open(FilesDialogComponent, {
          data: updatedProject.files,
          autoFocus: false,
        });
        dialogRef.afterClosed().subscribe((shouldRefresh: boolean) => {
          if (shouldRefresh) {
            this.loadProjects(); 
          }
        });
      },
      error: (err) => {
        console.error('Error al actualizar archivos del proyecto:', err);
      },
    });
  }


  onProjectUpdate(updatedData: ProjectDAO) {
    if (!this.selectedProject) return;

    const id = this.selectedProject.id;

    this.projectService.updateProject(id, updatedData).subscribe({
      next: () => {
        console.log("Proyecto actualizado");
        this.loadProjects(); 
        this.onEditCancel(); 
        setTimeout(() => {
          this.formSection?.nativeElement.scrollIntoView({
            behavior: "smooth",
            block: "start",
          });
        }, 0);
        setTimeout(() => {
          (document.activeElement as HTMLElement)?.blur();
          this.dialog.open(ReusableDialogComponent, {
            data: {
              title: "¡Proyecto actualizado!",
              message: "El proyecto se ha actualizado correctamente.",
              buttonText: "Aceptar",
            },
          });
        }, 300);
      },
      error: (err) => {
        console.error("Error al actualizar proyecto:", err);
      },
    });
  }

  loadClients() {
    this.clientService.getClients({state: "ACTIVE", size: 100}).subscribe({
      next: (response) => {
        this.clients = response.content;
      },
      error: (err) => {
        console.error("Error al cargar los clientes:", err);
      },
    });
  }

  private loadPrivileges(): void {
    const privileges = this.authService.userPrivileges;
    const modulePrivilege = privileges.find(
      (p) => p.module === this.CURRENT_MODULE
    );
    this.canRead = modulePrivilege?.isReadable ?? false;
    this.canCreate = modulePrivilege?.isCreatable ?? false;
    this.canUpdate = modulePrivilege?.isUpdatable ?? false;
    this.canDelete = modulePrivilege?.isDeletable ?? false;
  }

  ngOnInit(): void {
    this.loadClients();
    this.loadPrivileges();
    //const fechaISO = '2025-07-18T12:18:54.744672';
    //console.log('Date interpretada por el navegador:', new Date(fechaISO).toString());
    this.searchForm.get("filterKey")?.valueChanges.subscribe(() => {
      this.searchForm.get("filterValue")?.setValue("");
      this.currentPage = 0;
      this.loadProjects();
    });

    this.searchForm
      .get("filterValue")
      ?.valueChanges.pipe(debounceTime(300), distinctUntilChanged())
      .subscribe(() => {
        this.currentPage = 0;
        this.loadProjects();
      });

    this.loadProjects();

  }

  toggleSortById() {
    this.sortDirection = this.sortDirection === "asc" ? "desc" : "asc";
    this.loadProjects();
  }

  loadProjects(): void {
    const key = this.searchForm.value.filterKey!;
    const value = this.searchForm.value.filterValue!;
    const filters = key && value ? {[key]: value} : {};

    this.projectService
      .getProjects({
        page: this.currentPage,
        size: this.pageSize,
        sort: `${this.sortField},${this.sortDirection}`,
        ...filters,
      })
      .subscribe({
        next: (res: ProjectsResponse) => {
          this.projects = res.content;
          this.totalPages = res.totalPages;
        },
        error: (err) => {
          console.error("Error al cargar proyectos:", err);
        },
      });
  }

  confirmDelete(project: Project) {
    (document.activeElement as HTMLElement)?.blur();
    const dialogRef = this.dialog.open(ReusableDialogComponent, {
      data: {
        title: "Confirmar eliminación",
        message: `¿Estás seguro de eliminar el proyecto #${project.id}?`,
        showConfirmButtons: true,
        cancelText: "Cancelar",
        confirmText: "Eliminar",
      },
    });

    dialogRef.afterClosed().subscribe((result) => {
      if (result === true) {
        this.projectService.deleteProject(project.id).subscribe({
          next: () => {
            this.loadProjects();
            (document.activeElement as HTMLElement)?.blur();
            this.dialog.open(ReusableDialogComponent, {
              data: {
                title: "Proyecto eliminado",
                message: "El proyecto fue eliminado exitosamente.",
                buttonText: "Aceptar",
              },
            });
          },
          error: () => {
            (document.activeElement as HTMLElement)?.blur();
            this.dialog.open(ReusableDialogComponent, {
              data: {
                title: "Error",
                message: "No se pudo eliminar el proyecto.",
                buttonText: "Aceptar",
              },
            });
          },
        });
      }
    });
  }

  onPageChange(newPage: number) {
    this.currentPage = newPage;
    this.loadProjects(); 
  }

  onPageSizeChange(newSize: string) {
    this.pageSize = newSize;
    this.currentPage = 0; 
    this.loadProjects();
  }

  
}
