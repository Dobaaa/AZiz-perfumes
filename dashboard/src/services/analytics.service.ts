import axiosInstance from "../lib/axiosInstance";
import type { AnalyticsSummary, SalesChartPoint, TopProductPoint } from "../types";

type ApiResponse<T> = {
  success: boolean;
  data: T;
  message?: string | null;
};

export async function getAnalyticsSummary(dateFrom?: string, dateTo?: string): Promise<AnalyticsSummary> {
  const response = await axiosInstance.get<ApiResponse<AnalyticsSummary>>("/admin/analytics/summary", {
    params: {
      date_from: dateFrom,
      date_to: dateTo,
    },
  });
  return response.data.data;
}

export async function getSalesChart(dateFrom?: string, dateTo?: string): Promise<SalesChartPoint[]> {
  const response = await axiosInstance.get<ApiResponse<SalesChartPoint[]>>("/admin/analytics/sales-chart", {
    params: {
      date_from: dateFrom,
      date_to: dateTo,
    },
  });
  return response.data.data ?? [];
}

export async function getTopProducts(dateFrom?: string, dateTo?: string): Promise<TopProductPoint[]> {
  const response = await axiosInstance.get<ApiResponse<TopProductPoint[]>>("/admin/analytics/top-products", {
    params: {
      date_from: dateFrom,
      date_to: dateTo,
    },
  });
  return response.data.data ?? [];
}
