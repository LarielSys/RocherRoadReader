import { CommonModule } from '@angular/common';
import { AfterViewInit, Component, EventEmitter, inject, Input, OnChanges, Output, SimpleChanges } from '@angular/core';
import { AbstractControl, FormControl, FormGroup, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatSelectChange, MatSelectModule } from '@angular/material/select';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { map, Observable, startWith } from 'rxjs';
import { CARRETERA_OPTIONS, CUERPO_OPTIONS, TIPO_CARRIL_OPTIONS, TIPO_INSPECCION_OPTIONS } from '../../commons/constants/options';
import { KmRangeErrorStateMatcher, kmRangeValidator, positiveNumberOrEqualToZeroValidator, positiveNumberValidator } from '../../commons/utils';
import { ViewChild } from '@angular/core';
import { FormGroupDirective } from '@angular/forms';
import { Project, ProjectDAO } from '../../interfaces/project.interface';
import { Client } from '../../interfaces/client.interface';
import { ClienteService } from '../../services/cliente.service';
import { ProjectService } from '../../services/proyectos.service';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';

@Component({
  selector: 'app-generar-proyecto',
  standalone: true,
 imports: [
    ReactiveFormsModule, 
    CommonModule,
    MatFormFieldModule,
    MatInputModule,
    MatAutocompleteModule,
    MatSelectModule,
    MatDatepickerModule,
    MatNativeDateModule,
    MatButtonModule,
    MatIconModule,
    MatDialogModule
  ],
  templateUrl: './generar-proyecto.component.html',
  styleUrl: './generar-proyecto.component.css',
})

export class GenerarProyectoComponent implements OnChanges, AfterViewInit {
  //private dialog = inject(MatDialog);
  
  @ViewChild(FormGroupDirective) formGroupDirective!: FormGroupDirective;

  @Input() initialData?: Project | null;
  @Input() isEditMode: boolean = false;

  @Output() formSaved = new EventEmitter<ProjectDAO>();
  @Output() cancel = new EventEmitter<void>();

  clients: Client[] = [];
  projects: Project[] = [];
  
  private projectService = inject(ProjectService);
  private clientService = inject(ClienteService);

  carreteraOptions = CARRETERA_OPTIONS;
  tipoInspeccionOptions = TIPO_INSPECCION_OPTIONS;
  cuerpoOptions = CUERPO_OPTIONS;
  tipoCarrilOptions = TIPO_CARRIL_OPTIONS;

  filteredCarreteras$!: Observable<string[]>;
  filteredInspeccion$!: Observable<string[]>;
  filteredCuerpos$!: Observable<string[]>;
  filteredCarriles$!: Observable<string[]>;

  reporteForm: FormGroup = new FormGroup({});
  successMessage: string = '';
  errorMessage: string = '';
  kmRangeMatcher = new KmRangeErrorStateMatcher();


  ngOnInit() {
    //this.dialog.open(SuccessDialogComponent); // prueba directa
    this.loadClients();
    this.reporteForm = new FormGroup({
      cliente: new FormControl('', Validators.required),
      ejecutora: new FormControl('Rocher Ingeniería S.A de C.V.', Validators.required),
      obra: new FormControl('', Validators.required),
      contrato: new FormControl(''),
      tramo: new FormControl('', Validators.required),
      kmInicio: new FormControl('', [Validators.required,positiveNumberOrEqualToZeroValidator]),
      kmFinal: new FormControl('', [Validators.required,positiveNumberValidator]),
      carretera: new FormControl('', Validators.required),
      fechaCalculo: new FormControl(''),
      tipoInspeccion: new FormControl('', Validators.required),
      medidas: new FormControl('', Validators.required),
      cuerpo: new FormControl('', Validators.required),
      acotamiento: new FormControl('', Validators.required),
      anchoAcotamiento: new FormControl({ value: '', disabled: false }, [Validators.required, positiveNumberValidator]),
      tipoCarril: new FormControl('', Validators.required),
      anchoCarril : new FormControl('', [Validators.required, positiveNumberValidator]),
      aperturaGrieta: new FormControl('', [Validators.required, positiveNumberValidator]),
      seccion1: new FormControl('',[Validators.required,positiveNumberValidator]),
      seccion2: new FormControl('', [Validators.required,positiveNumberValidator]),
      seccion3: new FormControl('', [Validators.required,positiveNumberValidator]),
      capaAnalizada: new FormControl('', Validators.required),
    },{ validators: kmRangeValidator });
    this.reporteForm.get('acotamiento')?.valueChanges.subscribe((valor: string) => {
      const anchoControl = this.reporteForm.get('anchoAcotamiento');
      if (valor === 'NO') {
        anchoControl?.setValue(0);
        anchoControl?.disable();
      } else {
        anchoControl?.enable();
      }
    });
    this.filteredCarreteras$ = this.createFilter('carretera', this.carreteraOptions);
    this.filteredInspeccion$ = this.createFilter('tipoInspeccion', this.tipoInspeccionOptions);
    this.filteredCuerpos$ = this.createFilter('cuerpo', this.cuerpoOptions);
    this.filteredCarriles$ = this.createFilter('tipoCarril', this.tipoCarrilOptions);
  }
  private needsPatch = false;

  ngAfterViewInit(): void {
    if (this.initialData) {
      // Solo hacemos patch aquí si hay initialData
      setTimeout(() => this.patchFormWithInitialData());
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['initialData'] && this.initialData) {
      if (this.reporteForm?.controls) {
        // Si el formulario ya está inicializado
        this.patchFormWithInitialData();
      } else {
        // Si aún no, lo hacemos en ngAfterViewInit
        this.needsPatch = true;
      }
    }
  }

  private patchFormWithInitialData(): void {
    const d = this.initialData!;
    this.reporteForm.patchValue({
      cliente: d.clientId,
      obra: d.work,
      tramo: d.section,
      kmInicio: d.kmStart,
      kmFinal: d.kmEnd,
      carretera: d.highwayRoad,
      tipoInspeccion: d.inspectionType,
      medidas: d.measuresToBeEvaluated,
      cuerpo: d.direction,
      acotamiento: d.dimensioning,
      anchoAcotamiento: Number(d.width),
      tipoCarril: d.lane,
      anchoCarril: Number(d.laneWidth),
      aperturaGrieta: Number(d.maximumCrackOpening),
      seccion1: d.sectioning[0],
      seccion2: d.sectioning[1],
      seccion3: d.sectioning[2],
      capaAnalizada: d.analyzedLayer,
      contrato: d.contract,
      fechaCalculo: d.calculationDate,
      ejecutora: d.executor,
    });
  }


  loadClients() {
    this.clientService.getClients({ state: 'ACTIVE', size: 100 }).subscribe({
      next: (response) => {
        this.clients = response.content;
      },
      error: (err) => {
        console.error('Error al cargar los clientes:', err);
      }
    });
  }

  createFilter(controlName: string, options: string[]): Observable<string[]> {
    return this.reporteForm.get(controlName)!.valueChanges.pipe(
      startWith(''),
      map(value => this.filterOptions(value || '', options))
    );
  }

  private filterOptions(value: string, options: string[]): string[] {
    const filterValue = value.toLowerCase();
    return options.filter(option => option.toLowerCase().includes(filterValue));
  }

  buildProjectDAO(formValue: any): ProjectDAO {
    return {
      clientId: formValue.cliente,
      work: formValue.obra,
      section: formValue.tramo,
      highwayRoad: formValue.carretera,
      inspectionType: formValue.tipoInspeccion,
      lane: formValue.tipoCarril,
      kmStart: (formValue.kmInicio),
      kmEnd: (formValue.kmFinal),
      maximumCrackOpening: String(formValue.aperturaGrieta),
      analyzedLayer: formValue.capaAnalizada,//formValue.acotamiento,
      direction: formValue.cuerpo,
      executor: formValue.ejecutora, // Usar el valor fijo ya que está disabled
      contract: formValue.contrato || '', // Manejar valores vacíos
      calculationDate: formValue.fechaCalculo,
      measuresToBeEvaluated: formValue.medidas,
      dimensioning: String(formValue.acotamiento),
      width: String(formValue.anchoAcotamiento),
      laneWidth: String(formValue.anchoCarril), 
      sectioning: [
        Number(formValue.seccion1),
        Number(formValue.seccion2),
        Number(formValue.seccion3),
      ],
    };
  }

  onCancel(): void {
    this.formGroupDirective.resetForm(); 

    this.reporteForm.get('ejecutora')?.setValue('Rocher Ingeniería S.A de C.V.');

    this.filteredCarreteras$ = this.createFilter('carretera', this.carreteraOptions);
    this.filteredInspeccion$ = this.createFilter('tipoInspeccion', this.tipoInspeccionOptions);
    this.filteredCuerpos$ = this.createFilter('cuerpo', this.cuerpoOptions);
    this.filteredCarriles$ = this.createFilter('tipoCarril', this.tipoCarrilOptions);
    this.cancel.emit(); 
  }
  
 onSubmit() {
  console.log('Estado del formulario:', this.reporteForm.valid);
  console.log('Errores del formulario:', this.getFormErrors());

  if (this.reporteForm.valid) {
    const rawFormValue = this.reporteForm.getRawValue();
    const projectDAO = this.buildProjectDAO(rawFormValue);
    console.log('DAO del proyecto:', projectDAO);

    if (this.isEditMode && this.initialData) {
      // Emitimos al componente padre para que él haga la actualización con el ID
      this.formSaved.emit(projectDAO);
      //this.dialog.open(SuccessDialogComponent);
      return;
    } else {
      // Solo en modo creación se llama al servicio
      this.projectService.createProject(projectDAO).subscribe({
        next: (createdProject) => {
          this.successMessage = 'Proyecto con ID ' + createdProject.id + ' creado con éxito';
          this.errorMessage = '';
          this.formGroupDirective.resetForm();
          this.reporteForm.get('ejecutora')?.setValue('Rocher Ingeniería S.A de C.V.');
        },
        error: (err) => {
          this.errorMessage = 'Error al crear el proyecto, intenta nuevamente.';
          this.successMessage = '';
          console.error('Error al crear proyecto:', err);
    }});
    }
  } else {
    console.log('Formulario inválido');
    console.log('Valores del formulario:', this.reporteForm.value);
    this.reporteForm.markAllAsTouched();
    this.scrollToFirstInvalidControl();
  }
}


private scrollToFirstInvalidControl(): void {
  setTimeout(() => {
    // Primero busca el primer control inválido individual
    const firstInvalidControlName = Object.keys(this.reporteForm.controls).find(
      key => this.reporteForm.get(key)?.invalid
    );

    if (firstInvalidControlName) {
      const element = document.querySelector(`[formControlName="${firstInvalidControlName}"]`);
      if (element) {
        const matFormField = element.closest('mat-form-field');
        if (matFormField) {
          matFormField.scrollIntoView({ behavior: 'smooth', block: 'center' });
          return;
        } else {
          element.scrollIntoView({ behavior: 'smooth', block: 'center' });
          return;
        }
      }
    }

    // Si no hay controles individuales inválidos, pero el FormGroup tiene error invalidKmRange
    if (this.reporteForm.hasError('invalidKmRange')) {
      // Puedes elegir a qué control hacer scroll, por ejemplo 'kmFinal'
      const element = document.querySelector(`[formControlName="kmFinal"]`);
      if (element) {
        const matFormField = element.closest('mat-form-field');
        if (matFormField) {
          matFormField.scrollIntoView({ behavior: 'smooth', block: 'center' });
        } else {
          element.scrollIntoView({ behavior: 'smooth', block: 'center' });
        }
      }
    }
  }, 100);
}


  // Método auxiliar para debugging
  getFormErrors(): any {
    let formErrors: any = {};
    
    Object.keys(this.reporteForm.controls).forEach(key => {
      const controlErrors = this.reporteForm.get(key)?.errors;
      if (controlErrors) {
        formErrors[key] = controlErrors;
      }
    });
    
    return formErrors;
  }

  preventInvalidInput(event: KeyboardEvent): void {
  // Bloquea la letra "e", "+", "-" y otros caracteres no numéricos
  if (['e', 'E', '+', '-'].includes(event.key)) {
    event.preventDefault();
  }
}

}