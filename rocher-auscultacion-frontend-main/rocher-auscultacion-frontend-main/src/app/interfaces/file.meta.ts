export interface FileMeta {
  id: string;
  uuid: string;
  fileName: string;
  folder: string;
  fileExtension: string;
  fileMime: string;
  fileSize: number;
  uploadedSize: number;
  status: 'INITIATED' | 'PROCESSING' | 'IN_PROGRESS' | 'COMPLETED' | 'FAILED' | 'CANCELLED';
  percentage: number;
  route: string;
  totalLines: number;
  totalImages: number;
  rootModule: string;
  comments: string | null;
  multipartUploadId: string | null;
  createdAt: Date;
  updatedAt: Date;
}
