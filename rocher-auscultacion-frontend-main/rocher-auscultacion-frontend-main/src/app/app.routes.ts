import { Routes } from '@angular/router';
import { LoginPageComponent } from './components/login-page/login-page.component';
import { AuthGuard } from './guards/auth.guard';
import { CargaDeInsumosComponent } from './components/carga-de-insumos/carga-de-insumos.component';
import { DashboardLayoutComponent } from './components/dashboard-layout/dashboard-layout.component';
import { UsuarioComponent } from './components/usuario/usuario.component';
import { GenerarProyectoComponent } from './components/generar-proyecto/generar-proyecto.component';
import { ConsultaProyectosComponent } from './components/consulta-proyectos/consulta-proyectos.component';
import { PrivilegesGuard } from './guards/rol.privilege.guard';
import { Modules } from './commons/constants/modules';
import { ConsultaReportesComponent } from './components/consulta-reportes/consulta-reportes.component';
import { NotFoundPageComponent } from './components/not-found-page/not-found-page.component';
export const routes: Routes = [

  { path: '', component: LoginPageComponent },
  { path: 'login', component: LoginPageComponent },
  {
    path: 'api',
    component: DashboardLayoutComponent,
    canActivate: [AuthGuard],
    children: [
      {
        path: 'usuarios',
        component: UsuarioComponent,
        canActivate: [PrivilegesGuard],
        data: { module: Modules.USERS_MANAGEMENT_MODULE , access: 'read'}
      },
      {
        path: 'carga-de-insumos',
        component: CargaDeInsumosComponent,
        canActivate: [PrivilegesGuard],
        data: { module: Modules.MEDIA_MANAGEMENT_MODULE , access: 'create'}
      },
      {
        path: 'generar-proyecto',
        component: GenerarProyectoComponent,
        canActivate: [PrivilegesGuard],
        data: { module: Modules.PROJECTS_MANAGEMENT_MODULE , access: 'create'}
      },
      {
        path: 'consultar-proyectos',
        component: ConsultaProyectosComponent,
        canActivate: [PrivilegesGuard],
        data: { module: Modules.PROJECTS_MANAGEMENT_MODULE, access: 'read' }
      },
      {
        path: 'consultar-reportes',
        component: ConsultaReportesComponent,
        canActivate: [PrivilegesGuard],
        data: { module: Modules.REPORTS_MANAGEMENT_MODULE , access: 'read'}
      }
    ]
  },

  { path: '**', component: NotFoundPageComponent }
];
export default routes;