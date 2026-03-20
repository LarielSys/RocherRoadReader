import { Project } from "./project.interface";


export interface Client {
  id: number;
  identifier: string;
  name: string;
  rfc: string;
  city: string;
  address: string;
  state: string;
  comments: string;
  projects: Project[];
}

export interface ClientResponse {
  content: Client[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}
