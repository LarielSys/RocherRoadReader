import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component } from '@angular/core';
import {EventEmitter, Input, Output } from '@angular/core';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';

@Component({
  selector: 'app-paginacion',
  standalone: true,
  imports: [MatFormFieldModule,
      MatInputModule,
      MatSelectModule,CommonModule],
  templateUrl: './paginacion.component.html',
  styleUrl: './paginacion.component.css',
})

export class PaginacionComponent {
  @Input() currentPage: number = 0;
  @Input() totalPages: number = 1;
  @Input() pageSize: string = '10';
  @Input() pageSizeOptions: { label: string; value: string; }[] = [
    { label: '5', value: '5' },
    { label: '10', value: '10' },
    { label: '20', value: '20' },
  ];

  @Output() pageChange = new EventEmitter<number>();
  @Output() pageSizeChange = new EventEmitter<string>();

  previousPage() {
    if (this.currentPage > 0) {
      this.pageChange.emit(this.currentPage - 1);
    }
  }

  nextPage() {
    if (this.currentPage + 1 < this.totalPages) {
      this.pageChange.emit(this.currentPage + 1);
    }
  }

  onPageSizeChange(newSize: string) {
    this.pageSizeChange.emit(newSize);
  }

  goToPage(event: any) {
    const pageNumber = parseInt(event.target.value);
    
    if (pageNumber && pageNumber >= 1 && pageNumber <= this.totalPages) {
      // Convertir a índice base 0
      const pageIndex = pageNumber - 1;
      if (pageIndex !== this.currentPage) {
        this.pageChange.emit(pageIndex);
      }
    } else {
      // Si el número es inválido, restaurar el valor actual
      event.target.value = this.currentPage + 1;
    }
  }
}