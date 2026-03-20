import { CommonModule } from '@angular/common';
import { Component, Inject } from '@angular/core'; 
import { MatButtonModule } from '@angular/material/button';
import { MatDialogRef, MAT_DIALOG_DATA, MatDialogModule } from '@angular/material/dialog';

@Component({
  selector: 'app-reusable-dialog',
  standalone: true,
  imports: [MatDialogModule,MatButtonModule, CommonModule],
  templateUrl: './reusable-dialog.component.html',
  styleUrl: './reusable-dialog.component.css',
})
// reusable-dialog.component.ts
export class ReusableDialogComponent {
  constructor(
    public dialogRef: MatDialogRef<ReusableDialogComponent>,
    @Inject(MAT_DIALOG_DATA)
    public data: {
      title?: string;
      message: string;
      buttonText?: string;
      cancelText?: string;
      confirmText?: string;
      showConfirmButtons?: boolean;
    }
  ) {}
  onCancel(): void {
    this.dialogRef.close(false);
  }
   onConfirm(): void {
    this.dialogRef.close(true); 
  }
}
