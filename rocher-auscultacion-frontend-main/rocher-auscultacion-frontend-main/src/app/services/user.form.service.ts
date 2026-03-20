import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { phoneDigitsRangeValidator, passwordMatchValidator } from '../commons/utils';
import { UpdateUserWithOptionalPassword } from '../interfaces/user.interface';


@Injectable({
  providedIn: 'root'
})
export class UserFormService {
  private readonly PASSWORD_VALIDATORS = [
    Validators.minLength(8),
    Validators.pattern(/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[\W_]).+$/),
  ];
//
  buildForm(isEditMode = false): FormGroup {
    return new FormGroup(
      {
        firstName: new FormControl('', Validators.required),
        paternalLastName: new FormControl('', Validators.required),
        maternalLastName: new FormControl('', Validators.required),
        email: new FormControl('', [Validators.required, Validators.email]),
        phone: new FormControl('', [Validators.required, phoneDigitsRangeValidator]),
        password: new FormControl('', isEditMode ? [] : [Validators.required]),
        passwordConfirmation: new FormControl('', isEditMode ? [] : [Validators.required]),
        role: new FormControl('', Validators.required),
        state: new FormControl({ value: 'ACTIVE', disabled: true }),
      },
      { validators: passwordMatchValidator }
    );
  }


  setPasswordValidators(form: FormGroup, required: boolean): void {
    const passwordValidators = [...this.PASSWORD_VALIDATORS];
    if (required) {
      passwordValidators.unshift(Validators.required);
    }

    form.get('password')?.setValidators(passwordValidators);
    form.get('passwordConfirmation')?.setValidators(
      required ? [Validators.required] : []
    );

    form.get('password')?.updateValueAndValidity();
    form.get('passwordConfirmation')?.updateValueAndValidity();
  }

  resetForm(form: FormGroup): void {
    form.reset({
      firstName: '',
      paternalLastName: '',
      maternalLastName: '',
      email: '',
      phone: '',
      password: '',
      passwordConfirmation: '',
      role: '',
      state: 'ACTIVE',
    });

    form.get('state')?.disable();
    this.setPasswordValidators(form, true);
  }

  configureFormForEdit(form: FormGroup, user: any): void {
    form.patchValue({
      firstName: user.firstName,
      paternalLastName: user.paternalLastName,
      maternalLastName: user.maternalLastName,
      email: user.email,
      phone: user.phone.replace(/\D/g, ''),
      role: user.role.name,
      state: user.state || 'ACTIVE',
    });

    form.get('state')?.enable();
    this.setPasswordValidators(form, false);
  }

  extractUserForUpdate(form: FormGroup, userId: number): UpdateUserWithOptionalPassword {
    const raw = form.getRawValue();
    const update: UpdateUserWithOptionalPassword = {
      id: userId,
      firstName: raw.firstName,
      paternalLastName: raw.paternalLastName,
      maternalLastName: raw.maternalLastName,
      email: raw.email,
      phone: raw.phone,
      role: raw.role,
      state: raw.state,
    };

    if (raw.password && raw.password.trim() !== '') {
      update.password = raw.password;
      update.passwordConfirmation = raw.passwordConfirmation;
    }

    return update;
  }
}
