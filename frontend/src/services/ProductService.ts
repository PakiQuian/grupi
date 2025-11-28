export interface MyProductsParams {
  company_id: number;
  search?: string;
  page?: number;
  order_by?: string;
  desc?: boolean;
}
import api from "./api";
import type { Product } from "@/models";

export interface ProductListParams {
  page?: number;
}

export interface CreateProductData {
  name: string;
  description: string;
  price: number;
  imageId: number;
  categoryId: number;
}

export interface EditProductData {
  name: string;
  description: string;
  price: number;
  categoryId: number;
}

export class ProductService {
  async list(
    params?: ProductListParams
  ): Promise<{ data: Product[]; totalCount: number }> {
    const response = await api.get("/products", { params });
    return {
      data: response.data,
      totalCount: parseInt(response.headers["x-total-count"] || "0", 10),
    };
  }

  async getById(id: number): Promise<Product> {
    const response = await api.get(`/products/${id}`, {
      headers: {
        Accept: "application/vnd.grupi.product.v1+json",
      },
    });
    return response.data;
  }

  async create(data: CreateProductData): Promise<Product> {
    const response = await api.post("/products", data, {
      headers: {
        "Content-Type": "application/vnd.grupi.product.v1+json",
      },
    });
    return response.data;
  }

  async update(id: number, data: EditProductData): Promise<void> {
    await api.patch(`/products/${id}`, data, {
      headers: {
        "Content-Type": "application/vnd.grupi.product.v1+json",
      },
    });
  }
}

export const productService = new ProductService();
