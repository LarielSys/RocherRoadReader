import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';

@Component({
  selector: 'app-generacion-reporte',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule],
  templateUrl: './generacion-reporte.component.html',
  styleUrl: './generacion-reporte.component.css',
})
export class GeneracionReporteComponent implements OnInit {
  
  proyectoForm: FormGroup = new FormGroup({});
  formSubmitted = false;
  
  ngOnInit() {
    this.proyectoForm = new FormGroup({
      cliente: new FormControl('', Validators.required),
      obra: new FormControl('', Validators.required),
      carretera: new FormControl('', Validators.required),
      tramo: new FormControl('', Validators.required),
      subtramo: new FormControl('', Validators.required),
      kmIni: new FormControl('', Validators.required),
      kmFin: new FormControl('', Validators.required),
      ejecutora: new FormControl({value: 'Rocher Ingeniería S.A de C.V.', disabled: true}),
      contrato: new FormControl(''),
      tipoInspeccion: new FormControl('', Validators.required),
      fechaCalculo: new FormControl('', Validators.required),
      medidas: new FormControl('', Validators.required),
      cuerpo: new FormControl('', Validators.required),
      acotamiento: new FormControl('', Validators.required),
      tipoCarril: new FormControl('', Validators.required),
      ancho: new FormControl('', Validators.required),
      aperturaGrieta: new FormControl('', Validators.required),
      seccion1: new FormControl('', Validators.required),
      seccion2: new FormControl('', Validators.required),
      seccion3: new FormControl('', Validators.required),
    });
  }
  
  onSubmit() {
    this.proyectoForm.markAllAsTouched();
    this.formSubmitted = true;
    
    if (this.proyectoForm.valid) {
      const datos = this.proyectoForm.getRawValue();
      
      console.log('Datos capturados:', datos);
      
    } else {
      console.log('Formulario inválido');
      Object.keys(this.proyectoForm.controls).forEach(key => {
        const control = this.proyectoForm.get(key);
        if (control?.invalid) {
          console.log(`Campo ${key} es inválido:`, control.errors);
        }
      });
    }
  }
}