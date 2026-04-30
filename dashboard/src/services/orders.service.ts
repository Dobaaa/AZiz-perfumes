import axiosInstance from "../lib/axiosInstance";
import type { Order, OrderStatus, PaginatedResult } from "../types";

type ApiResponse<T> = {
  success: boolean;
  data: T;
  message?: string | null;
};

type PageResponse<T> = {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
};

export type OrdersQuery = {
  page: number;
  size: number;
  status?: OrderStatus;
  dateFrom?: string;
  dateTo?: string;
};

export async function getAdminOrders(params: OrdersQuery): Promise<PaginatedResult<Order>> {
  const response = await axiosInstance.get<ApiResponse<PageResponse<Order>>>("/admin/orders", {
    params: {
      page: params.page,
      size: params.size,
      status: params.status,
      date_from: params.dateFrom,
      date_to: params.dateTo,
    },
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

export async function getOrderById(orderId: string): Promise<Order> {
  const response = await axiosInstance.get<ApiResponse<Order>>(`/orders/${orderId}`);
  return response.data.data;
}

export async function updateOrderStatus(orderId: string, status: OrderStatus): Promise<Order> {
  const response = await axiosInstance.patch<ApiResponse<Order>>(`/admin/orders/${orderId}/status`, { status });
  return response.data.data;
}
