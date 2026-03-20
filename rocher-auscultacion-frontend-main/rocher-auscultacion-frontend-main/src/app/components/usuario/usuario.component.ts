import { Component, ElementRef, inject, OnInit, ViewChild } from "@angular/core";
import { FormControl, FormGroup, FormGroupDirective, ReactiveFormsModule } from "@angular/forms";
import { UserService } from "../../services/user.service";
import { CommonModule } from "@angular/common";
import { UpdateUserWithOptionalPassword, User, UsersResponse } from "../../interfaces/user.interface";
import { validateLettersOnly, validatePhoneInput, formatPhone, getRoleName, getStateName, ConfirmPasswordMatcher, } from "../../commons/utils";
import { ROLE_OPTIONS, STATE_OPTIONS, STATE_FILTER_OPTIONS, FILTER_KEY_OPTIONS, PAGE_SIZE_OPTIONS, } from "../../commons/constants/options";
import { combineLatest, debounceTime, distinctUntilChanged, startWith, Subject, takeUntil, } from "rxjs";
import { Modules } from "../../commons/constants/modules";
import { AuthService } from "../../services/auth.service";
import { UserFormService } from "../../services/user.form.service";
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatTooltipModule } from '@angular/material/tooltip';
import { NgxMaskDirective, provideNgxMask } from 'ngx-mask';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { ReusableDialogComponent } from '../../components/reusable-dialog-modal/reusable-dialog.component';
import { PaginacionComponent } from "../paginacion/paginacion.component";
import { Router } from "@angular/router";
import { Roles } from "../../commons/constants/roles";

@Component({
  selector: "app-dashboard-admin",
  standalone: true,
  imports: [
    ReactiveFormsModule,
    CommonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule,
    MatIconModule,
    MatTableModule, PaginacionComponent,
    MatTooltipModule, MatDialogModule, NgxMaskDirective
  ], providers: [provideNgxMask()],
  templateUrl: "./usuario.component.html",
  styleUrl: "./usuario.component.css",
})

export class UsuarioComponent implements OnInit {
  @ViewChild('formSection') formSection!: ElementRef;
  @ViewChild(FormGroupDirective) formGroupDirective!: FormGroupDirective;
  // Constantes internas del módulo
  private readonly CURRENT_MODULE = Modules.USERS_MANAGEMENT_MODULE;

  // Servicios inyectados
  private authService = inject(AuthService);
  private userService = inject(UserService);
  private userFormService = inject(UserFormService);
  currentUserId = this.authService.user()?.user?.id ?? null;


  // Constantes públicas para template
  public readonly roleOptions = ROLE_OPTIONS;
  public readonly stateOptions = STATE_OPTIONS;
  public readonly stateFilterOptions = STATE_FILTER_OPTIONS;
  public readonly filterKeyOptions = FILTER_KEY_OPTIONS;
  public readonly pageSizeOptions = PAGE_SIZE_OPTIONS;

  // Formularios y controles reactivos
  public userForm: FormGroup = new FormGroup({});
  public searchForm = new FormGroup({
    filterKey: new FormControl(""),
    filterValue: new FormControl(""),
  });
  public stateFilterControl = new FormControl("ALL");
  public pageSizeControl = new FormControl('10');

  // Flags y mensajes públicos para template
  public formSubmitted = false;
  public successMessage = "";
  public errorMessage = "";

  // Permisos visibles en template para mostrar/ocultar botones
  public canRead = false;
  public canCreate = false;
  public canUpdate = false;
  public canDelete = false;

  // Funciones de validación y formateo usadas en template
  public validateLettersOnly = validateLettersOnly;
  public validatePhoneInput = validatePhoneInput;
  public formatPhone = formatPhone;
  public getRoleName = getRoleName;
  public getStateName = getStateName;

  // Datos y estado visibles en template
  public users: User[] = [];
  public editingUserId: number | null = null;
  public isEditing = false;
  public hidePassword = true;

  // Orden y paginación visibles
  public sortDirection: "asc" | "desc" = "asc";
  public currentPage = 0;
  public totalPages = 0;

  // Variables internas
  public pageSize = '10';
  private totalElements = 0;
  sortField: string = "id";

  // Para desuscripción
  private destroy$ = new Subject<void>();
  private originalEmail: string | null = null;
  displayedColumns: string[] = ['id', 'fullName', 'email', 'phone', 'role', 'state'];
  confirmPasswordMatcher = new ConfirmPasswordMatcher();

  constructor(private dialog: MatDialog) {
    if (this.canDelete || this.canUpdate) {
      this.displayedColumns.push('actions');
    }
  }
  router = inject(Router);

  onPageChange(newPage: number) {
    this.currentPage = newPage;
    this.loadUsers(newPage);
  }

  onPageSizeChange(newSize: string) {
    this.pageSize = newSize;
    this.currentPage = 0;
    this.loadUsers(this.currentPage);
  }

  ngOnInit() {
    this.loadPrivileges();
    this.loadUsers();
    /*console.log("Privilegios:", {
      canRead: this.canRead,
      canCreate: this.canCreate,
      canUpdate: this.canUpdate,
      canDelete: this.canDelete,
    });*/

    this.userForm = this.userFormService.buildForm(this.isEditing);


    if (this.canRead) {
      // Observables para filtros y paginación
      combineLatest([
        this.pageSizeControl.valueChanges.pipe(startWith(this.pageSize)),
        this.stateFilterControl.valueChanges.pipe(startWith("ALL")),
        this.searchForm.valueChanges.pipe(
          startWith(this.searchForm.value),
          debounceTime(400),
          distinctUntilChanged()
        ),
      ])
        .pipe(takeUntil(this.destroy$))
        .subscribe(([pageSize, state, search]) => {
          this.pageSize = pageSize ?? '10';
          this.currentPage = 0;
          this.loadUsers();
        });
    }
  }

  ngOnDestroy() {
    this.destroy$.next();
    this.destroy$.complete();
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


  private resetForm() {
    this.userFormService.resetForm(this.userForm);
    this.errorMessage = "";
    this.successMessage = "";
    this.formSubmitted = false;
    this.editingUserId = null;
  }

  private configureFormForEdit(user: User) {
    this.userFormService.configureFormForEdit(this.userForm, user);
  }

  private getUserLoadParams() {
    const state = this.stateFilterControl.value;
    const { filterKey, filterValue } = this.searchForm.value ?? {};

    const params: any = {
      page: this.currentPage,
      size: this.pageSize,
      sort:
        this.sortField && this.sortDirection
          ? `${this.sortField},${this.sortDirection}`
          : undefined,
    };

    if (state && state !== "ALL") {
      params.state = state;
    }

    if (
      filterKey &&
      typeof filterValue === "string" &&
      filterValue.trim() !== ""
    ) {
      params[filterKey] = filterValue.trim();
    }

    return params;
  }

  loadUsers(currentPage?: number) {
    if (!this.canRead) return;

    if (currentPage !== undefined) {
      this.currentPage = currentPage;
    }

    this.userService.getUsers(this.getUserLoadParams()).subscribe({
      next: (response: UsersResponse) => {
        this.totalPages = response.page.totalPages;
        this.totalElements = response.page.totalElements;
        this.pageSize = String(response.page.size);

        if (response._embedded && response._embedded.userResources) {
          this.users = response._embedded.userResources
            .map((res) => res.user)
        } else {
          this.users = [];
        }
      },
      error: (err) => {
        this.setError(
          err.status === 400 ? err.error.message : "Error al cargar usuarios."
        );
        console.error("Error al cargar usuarios.", err);
        this.users = [];
      },
    });
  }

  onEdit(user: any) {
    this.isEditing = true;
    this.editingUserId = user.id;
    this.originalEmail = user.email;
    this.configureFormForEdit(user);
    if (user.id === this.currentUserId || user.role.name === Roles.SUPER_USER) {
      this.userForm.get('role')?.disable();
      this.userForm.get('state')?.disable();
    } else {
      this.userForm.get('role')?.enable();
      this.userForm.get('state')?.enable();
    }
    this.errorMessage = '';
    this.successMessage = '';
    setTimeout(() => {
      this.formSection?.nativeElement.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }, 100);
  }

  onDelete(user: any) {
    const confirmDelete = window.confirm(
      `¿Estás a punto de eliminar al usuario ${user.name}. ¿Continuar?`
    );
    if (confirmDelete) {
      this.userService.deleteUser(user.id).subscribe({
        next: () => {
          this.loadUsers();
        },
        error: (err) => {
          this.setError(
            err.status === 400 ? err.error.message : "Error al eliminar usuario."
          );
          console.error("Error al eliminar usuario.", err);
        },
      });
    }
  }

  confirmDelete(user: User) {
    (document.activeElement as HTMLElement)?.blur();
    const dialogRef = this.dialog.open(ReusableDialogComponent, {
      width: '90%',
      maxWidth: '450px',
      data: {
        title: 'Confirmar eliminación',
        message: `¿Estás seguro de eliminar al usuario "${user.email}"?`,
        showConfirmButtons: true,
        cancelText: 'Cancelar',
        confirmText: 'Eliminar'
      }
    });

    dialogRef.afterClosed().subscribe((confirmed: boolean) => {
      if (confirmed) {
        this.userService.deleteUser(user.id).subscribe({
          next: () => {
            this.loadUsers();
            this.setSuccess("Usuario eliminado correctamente.");
          },
          error: () => {
            this.setError("Error al eliminar usuario.");
          }
        });
      }
    });
  }

  confirmAndLogout(updatedUser: UpdateUserWithOptionalPassword): void {
    (document.activeElement as HTMLElement)?.blur();
    const dialogRef = this.dialog.open(ReusableDialogComponent, {
      width: '90%',
      maxWidth: '450px',
      data: {
        title: 'Confirmar actualización de correo electrónico',
        message: `Para aplicar los cambios, es necesario volver a iniciar sesión. Recuerda que deberás usar el nuevo correo electrónico para ingresar ¿Deseas continuar?`,
        showConfirmButtons: true,
        cancelText: 'Cancelar',
        confirmText: 'Actualizar y cerrar sesión'
      }
    });

    dialogRef.afterClosed().subscribe((confirmed: boolean) => {
      if (confirmed) {
        this.userService.updateUser(updatedUser).subscribe({
          next: () => {
            this.setSuccess("Usuario actualizado correctamente.");
            this.isEditing = false;
            this.loadUsers();
          },
          error: () => {
            this.setError("Error al actualizar usuario.");
          },
        });
        this.resetForm();
        this.authService.logout();
        this.router.navigate(['/login']);
      }
    });
  }

  onSubmit() {
    this.userForm.markAllAsTouched();
    this.formSubmitted = true;
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.editingUserId) {
      this.userFormService.setPasswordValidators(this.userForm, true);
      //console.log('Valores del formulario a enviar:', this.userForm.value);
      //console.log('Con getRawValue:', this.userForm.getRawValue());
    }

    if (this.userForm.invalid) return;

    this.editingUserId ? this.updateUser() : this.createUser();
    //this.formGroupDirective.resetForm(); 
    this.userForm.get('role')?.enable();

  }

  private createUser() {
    const newUser = this.userForm.getRawValue();
    //console.log(newUser);

    this.userService.createUser(newUser).subscribe({
      next: () => {
        this.formGroupDirective.resetForm();
        this.resetForm();
        this.setSuccess("Usuario creado correctamente.");
        this.loadUsers();
      },
      error: (err) => {
        this.setError(
          err.status === 400 ? err.error.message : "Error al crear usuario."
        );
        console.error("Error creación usuario:", err);
      },
    });
  }

  private updateUser() {
    const updatedUser = this.userFormService.extractUserForUpdate(
      this.userForm,
      this.editingUserId!
    );

    const isCurrentUser = this.editingUserId === this.currentUserId;
    const updatedEmail = updatedUser.email;

    if (isCurrentUser && this.originalEmail && this.originalEmail !== updatedEmail) {
      this.confirmAndLogout(updatedUser);
    } else {
      this.userService.updateUser(updatedUser).subscribe({
        next: () => {
          this.resetForm();
          this.formGroupDirective.resetForm();
          this.setSuccess("Usuario actualizado correctamente.");
          this.isEditing = false;

          this.loadUsers();
        },
        error: (err) => {
          this.setError(
            err.status === 400 ? err.error.message : "Error al actualizar usuario."
          );
          console.error("Error al actualizar usuario.", err);
        },
      });
    }
  }

  onCancel() {
    this.isEditing = false;
    this.formGroupDirective.resetForm();
    this.resetForm();
    this.userForm.get('role')?.enable();
  }

  goToPreviousPage() {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadUsers(this.currentPage);
    }
  }

  goToNextPage() {
    if (this.currentPage + 1 < this.totalPages) {
      this.currentPage++;
      this.loadUsers(this.currentPage);
    }
  }

  toggleSortById() {
    this.sortDirection = this.sortDirection === "asc" ? "desc" : "asc";
    this.loadUsers(this.currentPage);
  }
  toggleSort(field: string) {

    if (this.sortField === field) {
      this.sortDirection = this.sortDirection === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortField = field;
      this.sortDirection = 'asc';
    }

    this.loadUsers(this.currentPage);
  }

  isDeleteDisabled(user: User): boolean {
    return user.id === this.currentUserId || user.role.name === Roles.SUPER_USER;
  }

  getDeleteTooltip(user: User): string | null {
    if (user.id === this.currentUserId) {
      return null; // No tooltip para uno mismo (ya está deshabilitado)
    }
    if (user.role.name === Roles.SUPER_USER) {
      return 'No se puede eliminar un superusuario';
    }
    return 'Eliminar';
  }

  private setSuccess(message: string) {
    this.successMessage = message;
    this.errorMessage = "";
  }

  private setError(message: string) {
    this.errorMessage = message;
    this.successMessage = "";
  }
}
