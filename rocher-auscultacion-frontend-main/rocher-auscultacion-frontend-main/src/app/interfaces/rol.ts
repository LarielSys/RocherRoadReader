import { Privilege } from "./privilege.interface";

export enum RoleId {
  ADMIN = "ROLE_ADMIN",
  USER = "ROLE_USER",
  SUPERVISOR = "ROLE_SUPERVISOR"
}

export const RoleNameMap: Record<RoleId, string> = {
  [RoleId.ADMIN]: 'Administrador',
  [RoleId.USER]: 'Usuario',
  [RoleId.SUPERVISOR]: 'Supervisor'
};


export interface Role {
  name: string;                // Ej: 'ROLE_ADMIN'
  description: string;         // Ej: 'Full system access'
  privileges: Privilege[];    // Puede haber varias configuraciones por recurso
}
