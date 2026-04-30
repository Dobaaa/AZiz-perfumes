import { Layout, Button, Typography, Space, Avatar } from "antd";
import { LogOut, Menu as MenuIcon, User } from "lucide-react";
import { useState } from "react";
import { Outlet } from "react-router-dom";
import Sidebar from "./Sidebar";
import { useAuthStore } from "../../store/authStore";

const { Header, Sider, Content } = Layout;
const { Text } = Typography;

export default function AppLayout() {
  const [collapsed, setCollapsed] = useState(false);
  const logout = useAuthStore((state) => state.logout);
  const user = useAuthStore((state) => state.user);

  const handleLogout = () => {
    logout();
    window.location.href = "/login";
  };

  return (
    <Layout style={{ minHeight: "100vh" }}>
      <Sider
        breakpoint="lg"
        collapsedWidth={70}
        collapsible
        collapsed={collapsed}
        trigger={null}
        theme="light"
        style={{ borderInlineEnd: "1px solid #f0f0f0" }}
      >
        <div
          style={{
            height: 64,
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            fontWeight: 700,
            color: "#1a1a2e",
          }}
        >
          {collapsed ? "لوحة" : "لوحة الإدارة"}
        </div>
        <Sidebar collapsed={collapsed} />
      </Sider>
      <Layout>
        <Header
          style={{
            background: "#fff",
            paddingInline: 16,
            borderBottom: "1px solid #f0f0f0",
            display: "flex",
            alignItems: "center",
            justifyContent: "space-between",
          }}
        >
          <Button type="text" icon={<MenuIcon size={18} />} onClick={() => setCollapsed((v) => !v)} />

          <Space size={12}>
            <Avatar icon={<User size={16} />} />
            <Text>{user?.name ?? "المدير"}</Text>
            <Button type="text" icon={<LogOut size={16} />} onClick={handleLogout}>
              تسجيل خروج
            </Button>
          </Space>
        </Header>
        <Content style={{ padding: 16 }}>
          <Outlet />
        </Content>
      </Layout>
    </Layout>
  );
}
