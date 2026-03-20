import { Roles } from "./roles";

export interface SelectOption {
  label: string;
  value: string;
}
// Opciones para selects (nombres legibles)
export const ROLE_OPTIONS: SelectOption[] = [
  //{ label: "Super Usuario", value: Roles.SUPER_USER},
  { label: 'Administrador', value: Roles.ADMIN },
  { label: 'Usuario', value: Roles.USER },
  { label: 'Supervisor', value: Roles.SUPERVISOR }
];

export const STATE_OPTIONS: SelectOption[] = [
  { label: 'Activo', value: 'ACTIVE' },
  { label: 'Inactivo', value: 'INACTIVE' },
  { label: 'Bloqueado', value: 'BLOCKED' },
  { label: 'Eliminado', value: 'DELETED' }
];

export const STATE_FILTER_OPTIONS: SelectOption[] = [
  { label: 'Todos', value: 'ALL' },
  { label: 'Activos', value: 'ACTIVE' },
  { label: 'Inactivos', value: 'INACTIVE' },
  { label: 'Bloqueados', value: 'BLOCKED' },
  { label: 'Eliminados', value: 'DELETED' }
];

export const FILTER_KEY_OPTIONS: SelectOption[] = [
  { label: 'Nombre', value: 'firstName' },
  { label: 'Apellido Paterno', value: 'paternalLastName' },
  { label: 'Apellido Materno', value: 'maternalLastName' },
  { label: 'Correo', value: 'email' },
  { label: 'ID', value: 'ids' }
];

export const PAGE_SIZE_OPTIONS: SelectOption[] = [
  { label: '10', value: '10' },
  { label: '15', value: '15' },
  { label: '20', value: '20' },
  { label: '50', value: '50' }
];


export const CARRETERA_OPTIONS = [
  'Carretera México - Puebla',
  'Carretera Oaxaca - Istmo',
  'Circuito Exterior Mexiquense',
  'Autopista Perote',
];

export const TIPO_INSPECCION_OPTIONS = [
  'Pavimentos Rígidos',
  'Pavimentos Flexibles',
  'Puentes',
  'Señalamiento Horizontal',
];

export const CUERPO_OPTIONS = [
  'Unidireccional',
  'Bidireccional'
];

export const TIPO_CARRIL_OPTIONS = [
  'Carril 1',
  'Carril 2',
  'Carril Reversible',
  'Carril Auxiliar',
];
