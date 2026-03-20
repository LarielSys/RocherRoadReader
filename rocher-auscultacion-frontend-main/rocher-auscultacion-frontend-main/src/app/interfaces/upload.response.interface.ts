interface UploadResponse {
  success: boolean;
  message: string;
  uploadId: string;
  fileName: string;
  fileSize: number;
  imagesCount: number;
  linesCount: number;
}