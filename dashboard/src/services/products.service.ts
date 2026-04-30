import axiosInstance from "../lib/axiosInstance";
import type { PaginatedResult, Product, ProductPayload } from "../types";

type ApiResponse<T> = {
  success: boolean;
  data: T;
  message?: string | null;
  errors?: string[];
};

type PageResponse<T> = {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
};

export type ProductsQuery = {
  page: number;
  size: number;
  search?: string;
  category?: string;
  sort?: string;
};

export async function getProducts(params: ProductsQuery): Promise<PaginatedResult<Product>> {
  const response = await axiosInstance.get<ApiResponse<PageResponse<Product>>>("/products", {
    params,
  });
  const page = response.data.data;
  return {
    content: page.content,
    totalElements: page.totalElements,
    totalPages: page.totalPages,
    page: page.number,
    size: page.size,
  };
}

export async function createProduct(payload: ProductPayload): Promise<Product> {
  const response = await axiosInstance.post<ApiResponse<Product>>("/admin/products", payload);
  return response.data.data;
}

export async function updateProduct(id: string, payload: ProductPayload): Promise<Product> {
  const response = await axiosInstance.put<ApiResponse<Product>>(`/admin/products/${id}`, payload);
  return response.data.data;
}

export async function deleteProduct(id: string): Promise<void> {
  await axiosInstance.delete(`/admin/products/${id}`);
}
