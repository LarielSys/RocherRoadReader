import { Component, OnInit, ViewChild, inject } from '@angular/core';
import { FormGroup, FormControl, Validators, ReactiveFormsModule, FormGroupDirective } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { HttpClientModule } from '@angular/common/http';
import { ClienteService } from '../../services/cliente.service';
import { ProjectService } from '../../services/proyectos.service';
import { Client } from '../../interfaces/client.interface';
import { Project } from '../../interfaces/project.interface';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBarModule } from '@angular/material/snack-bar';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatCardModule } from '@angular/material/card';
import { MatDividerModule } from '@angular/material/divider';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSelectChange } from '@angular/material/select';
import { UploadService } from '../../services/upload.service';

@Component({
  selector: 'app-carga-de-insumos',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    HttpClientModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    MatProgressBarModule,
    MatSnackBarModule,
    MatTooltipModule,
    MatCardModule,
    MatDividerModule,
    MatProgressSpinnerModule
  ],
  templateUrl: './carga-de-insumos.component.html',
  styleUrls: ['./carga-de-insumos.component.css']
})export class CargaDeInsumosComponent implements OnInit {
  @ViewChild(FormGroupDirective) formGroupDirective!: FormGroupDirective;

  cargaForm = new FormGroup({
    cliente: new FormControl('', Validators.required),
    proyecto: new FormControl({ value: '', disabled: true }, Validators.required)
  });

  clients: Client[] = [];
  projects: Project[] = [];

  private clientService = inject(ClienteService);
  private projectService = inject(ProjectService);
  private uploadService = inject(UploadService);

  file: File | null = null;
  fileName: string | null = null;
  zipValidationError: string | null = null;
  errorMessage: string | null = null;
  successMessage: string | null = null;

  selectedClientId: number | null = null;
  selectedProjectId: number | null = null;

  isProcessing = false;
  isDragging = false;
  uploadProgress = 0;
  formSubmitted = false;

uploadRequest: { promise: Promise<UploadResponse>, cancel: () => void } | null = null;

  ngOnInit(): void {
    this.loadClients();
  }

  onClienteChange(event: MatSelectChange) {
    const clientId = parseInt(event.value, 10);
    this.selectedClientId = clientId;
    this.loadProjectsByClient(clientId);
    this.cargaForm.get('proyecto')?.enable();
  }

  onProjectoChange(event: MatSelectChange) {
    this.selectedProjectId = parseInt(event.value, 10);
  }

  loadClients() {
    this.clientService.getClients({ state: 'ACTIVE', size: 100 }).subscribe({
      next: (res) => (this.clients = res.content),
      error: (err) => console.error('Error cargando clientes:', err)
    });
  }

  loadProjectsByClient(clientId: number) {
    this.projectService.getProjects({ clientId }).subscribe({
      next: (res) => {
        this.projects = res.content;
        this.cargaForm.patchValue({ proyecto: '' });
        this.selectedProjectId = null;
      },
      error: (err) => console.error('Error cargando proyectos:', err)
    });
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (file) this.processFile(file);
    input.value = '';
  }

  onDragOver(event: DragEvent) {
    event.preventDefault();
    this.isDragging = true;
  }

  onDragLeave(event: DragEvent) {
    event.preventDefault();
    this.isDragging = false;
  }

  onDrop(event: DragEvent) {
    event.preventDefault();
    this.isDragging = false;
    const file = event.dataTransfer?.files[0];
    if (file) this.processFile(file);
  }

  sectionToDisplay(section: string): string {
    return section.replace('-', 'A');
  }
  
  async processFile(file: File) {
    this.uploadProgress = 0;
    const validation = this.uploadService.validateFile(file);

    if (!validation.valid) {
      this.zipValidationError = validation.message ?? 'Archivo ZIP inválido.';
      this.resetFile(false);
      return;
    }

    this.zipValidationError = null;
    this.file = file;
    this.fileName = file.name;
  }

async onSubmit() {
  this.formSubmitted = true;
  this.clearMessages();

  if (this.cargaForm.invalid) {
    this.cargaForm.markAllAsTouched();
    return;
  }

  if (!this.file) {
    this.zipValidationError = 'Debes seleccionar un archivo ZIP.';
    return;
  }

  const clienteId = this.cargaForm.value.cliente ?? '';
  const proyectoId = this.cargaForm.value.proyecto ?? '';

  this.setProcessingState(true);

  try {
    // ✅ Corregido: Guardamos el objeto con promise y cancel
    this.uploadRequest = this.uploadService.uploadFile(
      this.file,
      clienteId,
      proyectoId,
      (percent) => {
        console.log('Progreso recibido:', percent); // 🔍 Debug
        this.uploadProgress = percent;
      }
    );

    console.log('Iniciando upload...'); // 🔍 Debug

    const response = await this.uploadRequest.promise;

    console.log('Upload completado:', response); // 🔍 Debug

    this.resetAll();

    this.successMessage = `${response.message}<br>
    Número de imágenes: ${response.imagesCount}<br>
    Número de líneas: ${response.linesCount}<br>
    Para consultar el progreso de subida, ve a los archivos adjuntos del proyecto.`;

  } catch (error: any) {
    console.error('Error capturado en onSubmit:', error); // 🔍 Debug
    
    if (error.name === 'HttpErrorResponse' && error.status === 0) {
      this.errorMessage = 'Carga cancelada.';
    } else if (error.message === 'Upload cancelled') {
      this.errorMessage = 'Carga cancelada por el usuario.';
    } else {
      this.errorMessage = error?.error?.message || 'Error durante la carga.';
    }
  } finally {
    this.setProcessingState(false);
    this.uploadRequest = null;
    this.uploadProgress = 0; // ✅ Reset del progreso
  }
}

// Y también actualiza el método cancelUpload:

cancelUpload() {
  if (this.isProcessing && this.uploadRequest) {
    console.log('Cancelando upload...');
    this.uploadRequest.cancel();
    this.uploadRequest = null;
    this.setProcessingState(false);
    this.uploadProgress = 0;
    this.errorMessage = 'Carga cancelada por el usuario.';
  }else{
    this.resetAll();
  }
  
}


  resetFile(clearError = true) {
    this.file = null;
    this.fileName = null;
    this.uploadProgress = 0;
    this.clearMessages();
    if (clearError) this.zipValidationError = null;
  }
  setProcessingState(isProcessing: boolean) {
    this.isProcessing = isProcessing;

    if (isProcessing) {
      this.cargaForm.get('cliente')?.disable();
      this.cargaForm.get('proyecto')?.disable();
      // Deshabilita también otros controles si los tienes
    } else {
      this.cargaForm.get('cliente')?.enable();
      // Sólo habilita 'proyecto' si antes estaba habilitado (o controla este estado)
      if (this.selectedClientId) {
        this.cargaForm.get('proyecto')?.enable();
      }
    }
  }


  resetAll() {
    this.cargaForm.reset();
    this.selectedClientId = null;
    this.selectedProjectId = null;
    this.resetFile();
    this.clearMessages();
    this.formSubmitted = false;
    this.formGroupDirective.resetForm();
    this.cargaForm.get('proyecto')?.disable();
  }

  clearMessages() {
    this.successMessage = null;
    this.errorMessage = null;
  }

  get zipFileName() {
    return this.fileName;
  }

  get canSubmit(): boolean {
    return !!(this.selectedClientId && this.selectedProjectId && this.file && !this.isProcessing);
  }

  get showZipError(): boolean {
    return !!this.zipValidationError;
  }

  get showUploadError(): boolean {
    return !!this.errorMessage;
  }

  get progressPercentage(): string {
    return `${this.uploadProgress}%`;
  }
}