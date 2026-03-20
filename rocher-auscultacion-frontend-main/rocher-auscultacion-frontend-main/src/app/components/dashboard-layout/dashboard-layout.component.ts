import { Component, inject } from '@angular/core';

import { CommonModule } from '@angular/common';
import {
  getRoleName
} from "../../commons/utils";
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { filter } from 'rxjs';
import { Modules } from '../../commons/constants/modules';
import { environment } from '../../../environments/environment.dev';

const endpoints = environment.endpoints;

@Component({
  selector: 'app-dashboard-layout',
  standalone: true,
  imports: [CommonModule,RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './dashboard-layout.component.html',
  styleUrl: './dashboard-layout.component.css',
})
export class DashboardLayoutComponent { 

  authService = inject(AuthService);
  authStatus = this.authService.authStatus;

  user = this.authService.user;
  public getRoleName = getRoleName;
  roleName = this.user()?.user.role.name;
  sidebarOpen = false;

  toggleSidebar() {
    this.sidebarOpen = !this.sidebarOpen;
  }

  constructor(private router: Router) {
  this.router.events
    .pipe(filter(event => event instanceof NavigationEnd))
    .subscribe(() => {
      this.sidebarOpen = false;
    });
}
  menuItems = [
    { label: 'Usuarios', route: endpoints.usuarios, module: Modules.USERS_MANAGEMENT_MODULE },
    { label: 'Clientes', route: endpoints.clientes, module: Modules.CLIENTS_MANAGEMENT_MODULE },
    { label: 'Proyectos', route: endpoints.proyectos, module: Modules.PROJECTS_MANAGEMENT_MODULE },
    { label: 'Medios', route: endpoints.medios, module: Modules.MEDIA_MANAGEMENT_MODULE },
    { label: 'Reportes', route: endpoints.reportes, module: Modules.REPORTS_MANAGEMENT_MODULE },
  ];

  visibleItems = this.menuItems.filter(item =>
    this.authService.userPrivileges.some(p => p.module === item.module && p.isReadable)
  );
  
}
