import { environment } from "../../../environments/environment.dev";
import { Rutas } from "./rutas";

export class Modules {
  static readonly USERS_MANAGEMENT_MODULE = 'USERS_MANAGEMENT_MODULE';
  static readonly REPORTS_MANAGEMENT_MODULE = 'REPORTS_MANAGEMENT_MODULE';
  static readonly MEDIA_MANAGEMENT_MODULE = 'MEDIA_MANAGEMENT_MODULE';
  static readonly PROJECTS_MANAGEMENT_MODULE = 'PROJECTS_MANAGEMENT_MODULE';
  static readonly CLIENTS_MANAGEMENT_MODULE = 'CLIENTS_MANAGEMENT_MODULE';
}

export interface AppModuleRoute {
  route: string;
  access: 'read' | 'create';
}

export interface AppModuleConfig {
  module: string;
  label: string;
  routes: AppModuleRoute[];
}

export const APP_MODULES: AppModuleConfig[] = [
  {
    module: Modules.USERS_MANAGEMENT_MODULE,
    label: 'Usuarios',
    routes: [
      { route: Rutas.usuarios, access: 'read' }
    ]
  },
  {
    module: Modules.MEDIA_MANAGEMENT_MODULE,
    label: 'Carga de insumos',
    routes: [
      { route: Rutas.cargaDeInsumos, access: 'create' }
    ]
  },
  {
    module: Modules.PROJECTS_MANAGEMENT_MODULE,
    label: 'Proyectos',
    routes: [
      { route: Rutas.generarProyecto, access: 'create' },
      { route: Rutas.consultarProyectos, access: 'read' }
    ]
  },
  {
    module: Modules.REPORTS_MANAGEMENT_MODULE,
    label: 'Consulta de reportes',
    routes: [
      { route: Rutas.consultarReportes, access: 'read' }
    ]
  }
];
