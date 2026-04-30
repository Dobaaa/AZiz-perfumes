import { Navigate, Route, Routes, useLocation } from "react-router-dom";
import type { ReactNode } from "react";
import AppLayout from "../components/layout/AppLayout";
import LoginPage from "../pages/Login";
import DashboardPage from "../pages/Dashboard";
import ProductsListPage from "../pages/Products/ProductsList";
import OrdersListPage from "../pages/Orders/OrdersList";
import AnalyticsPage from "../pages/Analytics/AnalyticsPage";
import { useAuthStore } from "../store/authStore";

function ProtectedRoute({ children }: { children: ReactNode }) {
  const isAuthenticated = useAuthStore((state) => state.isAuthenticated);
  const location = useLocation();
  if (!isAuthenticated) {
    return <Navigate to="/login" replace state={{ from: location }} />;
  }
  return <>{children}</>;
}

function CategoriesPlaceholder() {
  return <div>صفحة الفئات - قريبًا</div>;
}

export default function AppRouter() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />

      <Route
        path="/"
        element={
          <ProtectedRoute>
            <AppLayout />
          </ProtectedRoute>
        }
      >
        <Route index element={<Navigate to="/dashboard" replace />} />
        <Route path="dashboard" element={<DashboardPage />} />
        <Route path="products" element={<ProductsListPage />} />
        <Route path="orders" element={<OrdersListPage />} />
        <Route path="categories" element={<CategoriesPlaceholder />} />
        <Route path="analytics" element={<AnalyticsPage />} />
      </Route>

      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  );
}
