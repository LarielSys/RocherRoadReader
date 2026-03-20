import {Component, effect, inject, signal, ViewChild} from '@angular/core';
import {FormBuilder, FormGroupDirective, ReactiveFormsModule, Validators} from '@angular/forms';
import {Router} from '@angular/router';

import { CommonModule } from '@angular/common';
import { AuthService } from '../../services/auth.service';

import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-login-page',
  standalone: true,
  imports: [ReactiveFormsModule,
    CommonModule,
    MatInputModule,
    MatButtonModule,
    MatFormFieldModule,
    MatIconModule],
  templateUrl: './login-page.component.html',
  styleUrl: './login-page.component.css',
})
export class LoginPageComponent {
  @ViewChild(FormGroupDirective) formGroupDirective!: FormGroupDirective; 
  
  fb = inject(FormBuilder);
  hasError = signal(false);
  isPosting = signal(false);
  router = inject(Router);
  formSubmitted = false;
  authService = inject(AuthService);
  errorMessage: string = "";
  isBlocked: boolean = false;
  hidePassword = true;

  loginForm = this.fb.group({
    ////////////USERNAME
    username: ['', [Validators.required]],
    password: ['', [Validators.required, Validators.minLength(6)]]
  });

 /*authStatusEffect = effect(() => {
  const status = this.authService.authStatus();
  console.log('AuthStatus:', status);

  if (status === 'authenticated') {
    console.log('User completo:', this.authService.user());
    console.log('Privilegios:', this.authService.userPrivileges);
    const route = this.authService.getFirstAccessibleRoute() || '/login';
    console.log('route:', route);
    this.router.navigateByUrl(route);
  }
});*/

 
 onSubmit() {
  this.formSubmitted = true;

  if (this.loginForm.invalid) {
    this.hasError.set(true);
    this.loginForm.markAllAsTouched();
    setTimeout(() => this.hasError.set(false), 2000);
    return;
  }

  const { username = '', password = '' } = this.loginForm.value;

  this.authService.login(username!, password!).subscribe({
    next: (isAuthenticated) => {
      if (isAuthenticated) {
        this.formSubmitted = false;
        this.loginForm.reset();
        const route = this.authService.getFirstAccessibleRoute() || '/not-found';
        console.log(route);
        this.formGroupDirective.resetForm(); 
        this.router.navigateByUrl(route);
      } else {
        this.hasError.set(true);
        setTimeout(() => this.hasError.set(false), 2000);
      }
    },
    error: (err) => {
  console.error('Login error', err);

  this.hasError.set(true);

  const errorBody = err?.error;

  // Caso cuenta bloqueada (generalmente 403 y mensaje específico)
  if (errorBody?.code === 403 && errorBody?.error?.toLowerCase().includes('bloqueada')) {
    this.isBlocked = true;
    this.errorMessage = errorBody.error;

  // Caso de intento fallido con 401 o 403 y failedLoginAttempts
  } else if ((err.status === 401 || err.status === 403) && typeof errorBody?.failedLoginAttempts === 'number') {
    const failedAttempts = errorBody.failedLoginAttempts;
    const maxAttempts = 4;
    const attemptsLeft = maxAttempts - failedAttempts;

    this.errorMessage = `Usuario y/o contraseña no válido, por favor recuerde que tiene ${attemptsLeft} intentos para ingresar al sistema, luego de esto su usuario será bloqueado.`;
    this.isBlocked = false;

  } else {
    // Otro tipo de error genérico
    this.errorMessage = errorBody?.error || 'Error desconocido';
    this.isBlocked = false;
  }

  setTimeout(() => this.hasError.set(false), 4000);
}
,
  });
}

}