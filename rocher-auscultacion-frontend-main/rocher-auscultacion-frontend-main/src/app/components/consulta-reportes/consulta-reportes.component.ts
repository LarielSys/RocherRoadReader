import { Component, inject } from '@angular/core';
import { AuthService } from '../../services/auth.service';


@Component({
  selector: 'app-consulta-reportes',
  standalone: true,
  imports: [],
  templateUrl: './consulta-reportes.component.html',
  styleUrl: './consulta-reportes.component.css',
})
export class ConsultaReportesComponent {
  authService = inject(AuthService);
 }
