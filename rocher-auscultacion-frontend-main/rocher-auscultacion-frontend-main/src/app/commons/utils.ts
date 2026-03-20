import { AbstractControl, FormControl, FormGroup, FormGroupDirective, NgForm, ValidationErrors, ValidatorFn, Validators } from "@angular/forms";
import { Roles } from "./constants/roles";
import { ErrorStateMatcher } from "@angular/material/core";



export function validateLettersOnly(event: KeyboardEvent) {
    const allowedPattern = /^[a-zA-ZÀ-ÿ\s]$/;
    const inputChar = event.key;

    if (!allowedPattern.test(inputChar)) {
      event.preventDefault();
    }
  }
  export function validatePhoneInput(event: KeyboardEvent) {
    const allowedPattern = /^[0-9]$/;
    const inputChar = event.key;

    if (!allowedPattern.test(inputChar)) {
      event.preventDefault();
    }
    //
  }

 export function formatPhone(phone: string): string {
  if (!phone) return "";

  let cleaned = phone.replace(/[^\d+]/g, "");

  if (!cleaned.startsWith("+52")) {
    cleaned = "+52" + cleaned.replace(/^\+?/, "").replace(/^52/, "");
  }

  let numberPart = cleaned.slice(3);
  numberPart = numberPart.slice(0, 15);

  if (numberPart.length <= 10) {
    // Formato 3-3-4
    const part1 = numberPart.substring(0, 3);
    const part2 = numberPart.substring(3, 6);
    const part3 = numberPart.substring(6);
    return `+52 ${part1} ${part2} ${part3}`;
  } else {
    // Formato 3-4-resto
    const part1 = numberPart.substring(0, 3);
    const part2 = numberPart.substring(3, 7);
    const part3 = numberPart.substring(7);
    return `+52 ${part1} ${part2} ${part3}`;
  }
}





  export function getRoleName(roleId?: string): string {
  switch (roleId) {
    case Roles.SUPER_USER:
      return "Super Usuario";
    case Roles.ADMIN:
      return "Administrador";
    case Roles.USER:
      return "Usuario";
    case Roles.SUPERVISOR:
      return "Supervisor";
    default:
      return "Desconocido";
  }
}

export function getStateName(state?: string): string {
  switch (state) {
    case "ACTIVE":
      return "Activo";
    case "INACTIVE":
      return "Inactivo";
    case "BLOCKED":
      return "Bloqueado";
    case "DELETED":
      return "Eliminado";
    default:
      return "Desconocido";
  }
}
  export function passwordMatchValidator(control: AbstractControl): ValidationErrors | null {
    const formGroup = control as FormGroup;
    const pass = formGroup.get("password")?.value;
    const confirm = formGroup.get("passwordConfirmation")?.value;
    return pass === confirm ? null : { mismatch: true };
  }

export class ConfirmPasswordMatcher implements ErrorStateMatcher {
  isErrorState(
    control: FormControl | null,
    form: FormGroupDirective | NgForm | null
  ): boolean {
    const parent = control?.parent;
    return !!(
      control &&
      (control.touched || (form && form.submitted)) &&
      parent &&
      (parent.hasError('mismatch') || control.hasError('required'))
    );
  }
}

export const phoneDigitsRangeValidator: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const val: string = control.value || '';
  const withoutPrefix = val.replace(/^\+\d{2}/, '');
  const digitsOnly = withoutPrefix.replace(/\D/g, '');

  const digitCount = digitsOnly.length;

  //console.log('Val:', val, '| DigitsOnly:', digitsOnly, '| Count:', digitCount);

  return digitCount >= 10 && digitCount <= 15
    ? null
    : { invalidPhoneLength: true };
};



export function positiveNumberValidator(control: AbstractControl): ValidationErrors | null {
  const rawValue = control.value;
  //console.log('Validando positiveNumberValidator:', rawValue);
  if (rawValue === null || rawValue === '') {
    return null;
  }
  const value = Number(rawValue);
  if (isNaN(value) || value <= 0) {
    console.log( true );
    return { positiveNumber: true };
  }
  return null;
}
export function positiveNumberOrEqualToZeroValidator(control: AbstractControl): ValidationErrors | null {
  const rawValue = control.value;
  if (rawValue === null || rawValue === '') {
    return null;
  }
  const value = Number(rawValue);
  if (isNaN(value) || value < 0) {
    console.log( true );
    return { positiveNumberOrZero: true };
  }
  return null;
}

export function kmRangeValidator(control: AbstractControl): ValidationErrors | null {
  const kmInicio = control.get('kmInicio')?.value;
  const kmFinal = control.get('kmFinal')?.value;

  // Convertir a número para comparar
  const kmInicioNum = Number(kmInicio);
  const kmFinalNum = Number(kmFinal);

  // Solo valida rango si ambos son números positivos > 0
  if (kmInicioNum > 0 && kmFinalNum > 0) {
    if (kmFinalNum <= kmInicioNum) {
      return { invalidKmRange: true };
    }
  }

  return null;
}

export class KmRangeErrorStateMatcher implements ErrorStateMatcher {
  isErrorState(control: FormControl | null, form: FormGroupDirective | NgForm | null): boolean {
    const parent = control?.parent;
    const isTouchedOrSubmitted = control && (control.touched || (form && form.submitted));
    const hasInvalidRangeError = parent && parent.hasError('invalidKmRange');
    const hasPositiveNumberError = control?.hasError('positiveNumber');

    return !!(
      isTouchedOrSubmitted && (hasInvalidRangeError || hasPositiveNumberError)
    );
  }
}


export function formatDateToGMT6(dateInput: number | string | Date): string {
  let date: Date;

  if (typeof dateInput === 'number') {
    date = new Date(dateInput * 1000);
  } else {
    date = new Date(dateInput);
  }

  const options: Intl.DateTimeFormatOptions = {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
    timeZone: 'America/Mexico_City'
  };

  return date.toLocaleString('es-MX', options);
}




