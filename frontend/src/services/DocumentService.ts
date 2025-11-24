import api from './api'
import type { Document } from '@/models'

export class DocumentService {
  async getById(id: number): Promise<Blob> {
    const response = await api.get(`/documents/${id}`, {
      responseType: 'blob'
    })
    return response.data
  }

  async upload(file: File): Promise<Document> {
    const formData = new FormData()
    formData.append('document', file)

    const response = await api.post('/documents', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
        'Accept': 'application/vnd.grupi.document.v1+json'
      }
    })
    return response.data
  }
}

export const documentService = new DocumentService()

