export interface ReportDTO {
  id: string;
  version: number;
  fileName: string;
  folder: string;
  fileExtension: string;
  fileMime: string;
  fileSize: number;
  uploadedSize: number;
  status: 'COMPLETED' | 'INITIATED' | 'FAILED'; // Puedes ajustar según tus posibles estados
  route: string;
  createdAt: string;  // ISO 8601 format
  updatedAt: string;  // ISO 8601 format
}
