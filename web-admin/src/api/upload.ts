import http from "./http";

export interface UploadResponse {
  fileId: number;
  fileName: string;
  fileType: string;
  storagePath: string;
  size: number;
}

export async function uploadFile(file: File, fileType = "other_file") {
  const formData = new FormData();
  formData.append("file", file);
  formData.append("fileType", fileType);

  return http.post("/files/upload", formData, {
    headers: {
      "Content-Type": "multipart/form-data"
    }
  }) as Promise<{
    code: number;
    message: string;
    data: UploadResponse;
  }>;
}

export async function uploadSignature(file: File) {
  const formData = new FormData();
  formData.append("file", file);

  return http.post("/signatures/upload", formData, {
    headers: {
      "Content-Type": "multipart/form-data"
    }
  }) as Promise<{
    code: number;
    message: string;
    data: UploadResponse;
  }>;
}
