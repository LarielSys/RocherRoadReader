import { Role, RoleId } from "./rol";


export interface User {
  id: number;
  firstName: string;
  paternalLastName: string;
  maternalLastName: string;
  email: string;
  phone: string;
  role: Role;
  state: 'ACTIVE' | 'BLOCKED' | 'INACTIVE' | string;
}

export interface UserResource {
  user: User;
  _links: {
    self: {
      href: string;
    };
  };
}

export interface Links {
  self: { href: string; templated?: boolean };
  next?: { href: string; templated?: boolean };
  first?: { href: string; templated?: boolean };
  last?: { href: string; templated?: boolean };
}

export interface PageInfo {
  size: number;
  totalElements: number;
  totalPages: number;
  number: number;
}

export interface UsersResponse {
  _embedded: {
    userResources: UserResource[];
  };
  _links: Links;
  page: PageInfo;
}

export interface UpdateUser {
  id?: number;
  firstName: string;
  paternalLastName: string;
  maternalLastName: string;
  email: string;
  phone: string;
  role: Role;
  state?: 'ACTIVO' | 'INACTIVO' | 'BLOCKED';
}

export interface UpdateUserWithOptionalPassword extends UpdateUser {
  password?: string;
  passwordConfirmation?: string;
}

export interface UserDTO {
  firstName: string;
  paternalLastName: string;
  maternalLastName: string;
  email: string;
  phone: string;
  password: string;
  passwordConfirmation: string;
  role: RoleId;
  status?: 'ACTIVE' | 'INACTIVE';
}