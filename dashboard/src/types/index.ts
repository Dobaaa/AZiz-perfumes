export interface AuthUser {
  id?: string;
  name: string;
  email: string;
  role?: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken?: string;
  tokenType?: string;
  expiresIn?: number;
}

export interface Product {
  id: string;
  nameAr: string;
  nameEn: string;
  descriptionAr: string;
  descriptionEn: string;
  price: number;
  salePrice: number | null;
  stockQuantity: number;
  sku: string;
  categoryId: string;
  categorySlug: string;
  active: boolean;
  featured: boolean;
  images: string[];
}

export interface ProductPayload {
  nameAr: string;
  nameEn: string;
  descriptionAr: string;
  descriptionEn: string;
  price: number;
  salePrice?: number | null;
  stockQuantity: number;
  sku: string;
  categoryId: string;
  active?: boolean;
  featured?: boolean;
  metaTitle?: string | null;
  metaDescription?: string | null;
  images?: string[];
}

export interface PaginatedResult<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  page: number;
  size: number;
}

export type OrderStatus =
  | "PENDING"
  | "CONFIRMED"
  | "PROCESSING"
  | "SHIPPED"
  | "DELIVERED"
  | "CANCELLED";

export interface OrderItem {
  productId: string;
  productNameAr: string;
  quantity: number;
  unitPrice: number;
  totalPrice: number;
}

export interface OrderAddress {
  fullName: string;
  phone: string;
  governorate: string;
  city: string;
  street: string;
}

export interface Order {
  id: string;
  orderNumber: string;
  userId: string;
  customerName: string;
  status: OrderStatus;
  totalAmount: number;
  paymentStatus: "PENDING" | "PAID" | "FAILED" | "REFUNDED";
  paymentMethod: string;
  paymobOrderId: string | null;
  shippingAddress: OrderAddress | null;
  notes: string | null;
  items: OrderItem[];
  createdAt: string;
}

export interface AnalyticsSummary {
  totalSales: number;
  totalOrders: number;
  newCustomers: number;
  avgOrderValue: number;
}

export interface SalesChartPoint {
  date: string;
  revenue: number;
  orders: number;
}

export interface TopProductPoint {
  productName: string;
  revenue: number;
}
