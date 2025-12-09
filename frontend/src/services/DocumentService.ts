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

    if (!(file instanceof File)) {
      throw new Error('Invalid file object');
    }

    if (file.size === 0) {
      throw new Error('File is empty');
    }

    const formData = new FormData();

    formData.append('document', file, file.name);

    const response = await api.post('/documents', formData, {
      headers: {

        Accept: 'application/vnd.grupi.document.picture.v1+json',
      },
    });
    return response.data;
  }

  async uploadReceipt(file: File): Promise<Document> {

    if (!(file instanceof File)) {
      throw new Error('Invalid file object');
    }

    if (file.size === 0) {
      throw new Error('File is empty');
    }

    const allowedTypes = ['application/pdf', 'image/jpeg', 'image/jpg', 'image/png'];
    if (!allowedTypes.includes(file.type)) {
      throw new Error('Invalid file type. Only PDF, JPEG, JPG, and PNG are allowed.');
    }

    const formData = new FormData();
    formData.append('document', file, file.name);

    const response = await api.post('/documents', formData, {
      headers: {

        Accept: 'application/vnd.grupi.document.receipt.v1+json',
      },
    });
    return response.data;
  }
}

export const documentService = new DocumentService();
