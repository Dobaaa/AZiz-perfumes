import { Menu } from "antd";
import type { MenuProps } from "antd";
import { BarChart2, Layers, Package, ShoppingCart, TrendingUp } from "lucide-react";
import { useLocation, useNavigate } from "react-router-dom";

const menuItems: MenuProps["items"] = [
  {
    key: "/dashboard",
    icon: <BarChart2 size={16} />,
    label: "لوحة التحكم",
  },
  {
    key: "/products",
    icon: <Package size={16} />,
    label: "المنتجات",
  },
  {
    key: "/orders",
    icon: <ShoppingCart size={16} />,
    label: "الطلبات",
  },
  {
    key: "/categories",
    icon: <Layers size={16} />,
    label: "الفئات",
  },
  {
    key: "/analytics",
    icon: <TrendingUp size={16} />,
    label: "التقارير",
  },
];

type SidebarProps = {
  collapsed: boolean;
};

export default function Sidebar({ collapsed }: SidebarProps) {
  const navigate = useNavigate();
  const location = useLocation();

  return (
    <Menu
      mode="inline"
      inlineCollapsed={collapsed}
      selectedKeys={[location.pathname]}
      items={menuItems}
      onClick={({ key }) => navigate(key)}
      style={{ borderInlineEnd: "none" }}
    />
  );
}
