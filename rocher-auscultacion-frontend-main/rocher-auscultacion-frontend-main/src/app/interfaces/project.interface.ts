import { Client } from "./client.interface";
import { FileMeta } from "./file.meta";
import { ReportDTO } from "./report.interface";

export interface Project {
  id: number;
  createdAt: string; // ISO string date
  updatedAt: string;
  clientId: number;
  client: Client,
  work: string;
  section: string;
  highwayRoad: string;
  inspectionType: string;
  lane: string;
  kmStart: number;
  kmEnd: number;
  maximumCrackOpening: string;
  analyzedLayer: string;
  direction: string,
  executor: string;
  contract: string;
  calculationDate: string;
  measuresToBeEvaluated: string;
  dimensioning: string;
  width: string;
  laneWidth: string;
  sectioning: number[];
  createdBy: string;
  updatedBy: string;
  files: FileMeta[];
  reports: ReportDTO[];
}

export interface ProjectDAO {
  clientId: number;
  work: string;
  section: string;
  highwayRoad: string;
  inspectionType: string;
  lane: string;
  kmStart: number;
  kmEnd: number;
  maximumCrackOpening: string;
  analyzedLayer: string;
  direction: string;
  executor: string;
  contract: string;
  calculationDate: string; // formato ISO, e.g. "2025-06-19T20:52:51.612Z"
  measuresToBeEvaluated: string;
  dimensioning: string;
  width: string;
  laneWidth: string;
  sectioning: number[]; // e.g. [0.1, 1.2, 3.4]
}

export interface SortInfo {
  sorted: boolean;
  unsorted: boolean;
  empty: boolean;
}

export interface Pageable {
  pageNumber: number;
  pageSize: number;
  sort: SortInfo;
  offset: number;
  paged: boolean;
  unpaged: boolean;
}

export interface ProjectsResponse {
  content: Project[];
  pageable: Pageable;
  totalPages: number;
  totalElements: number;
  last: boolean;
  first: boolean;
  size: number;
  number: number;
  sort: SortInfo;
  numberOfElements: number;
  empty: boolean;
}
