import api from "./api";
import type { Category } from "@/models";

export class CategoryService {
  async list(): Promise<Category[]> {
    const response = await api.get("/categories");
    return response.data;
  }

  async getById(id: number): Promise<Category> {
    const response = await api.get(`/categories/${id}`);
    return response.data;
  }

  async create(category: Omit<Category, "id">): Promise<Category> {
    const response = await api.post("/categories", category);
    return response.data;
  }

  async update(id: number, category: Partial<Category>): Promise<Category> {
    const response = await api.put(`/categories/${id}`, category);
    return response.data;
  }

  async delete(id: number): Promise<void> {
    await api.delete(`/categories/${id}`);
  }
}

export const categoryService = new CategoryService();
