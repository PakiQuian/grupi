import type { CachedListResponse } from '@/models/Http';
import api from './api';
import type { Document } from '@/models';

export class DocumentService {
  async getById(id: number): Promise<Blob> {
    const response = await api.get(`/documents/${id}`, {
      responseType: 'blob',
    });
    return response.data;
  }

  async upload(file: File): Promise<Document> {
    // Validate file
    if (!(file instanceof File)) {
      throw new Error('Invalid file object');
    }

    if (file.size === 0) {
      throw new Error('File is empty');
    }

    const formData = new FormData();
    // Append the file with its original name
    formData.append('document', file, file.name);

    const response = await api.post('/documents', formData, {
      headers: {
        // Don't set Content-Type - let axios/browser set it automatically with boundary
        Accept: 'application/vnd.grupi.document.picture.v1+json',
      },
    });
    return response.data;
  }
}

export const documentService = new DocumentService();
