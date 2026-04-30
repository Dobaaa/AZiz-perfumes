import { Button, Card, Form, Input, Typography, message } from "antd";
import type { FormProps } from "antd";
import { useNavigate } from "react-router-dom";
import axios from "axios";
import { useAuthStore } from "../store/authStore";
import type { AuthResponse } from "../types";

type LoginFormValues = {
  email: string;
  password: string;
};

type ApiResponse<T> = {
  success: boolean;
  data: T;
  message?: string | null;
};

const { Title, Text } = Typography;

export default function LoginPage() {
  const navigate = useNavigate();
  const setAuth = useAuthStore((state) => state.setAuth);

  const onFinish: FormProps<LoginFormValues>["onFinish"] = async (values) => {
    try {
      const response = await axios.post<ApiResponse<AuthResponse>>(
        `${import.meta.env.VITE_API_URL ?? "http://localhost:8080/api/v1"}/auth/login`,
        values
      );
      const data = response.data.data;
      setAuth({
        token: data.accessToken,
        refreshToken: data.refreshToken ?? null,
        user: {
          email: values.email,
          name: "Admin",
          role: "ADMIN",
        },
      });
      message.success("تم تسجيل الدخول بنجاح");
      navigate("/dashboard", { replace: true });
    } catch {
      message.error("فشل تسجيل الدخول. تأكد من البريد وكلمة المرور");
    }
  };

  return (
    <div
      style={{
        minHeight: "100vh",
        display: "grid",
        placeItems: "center",
        background: "#f5f7fb",
        padding: 16,
      }}
    >
      <Card style={{ width: "100%", maxWidth: 420 }}>
        <Title level={3} style={{ marginBottom: 8 }}>
          تسجيل الدخول
        </Title>
        <Text type="secondary">أدخل بيانات المدير للوصول إلى لوحة التحكم</Text>
        <Form<LoginFormValues> layout="vertical" onFinish={onFinish} style={{ marginTop: 20 }}>
          <Form.Item
            name="email"
            label="البريد الإلكتروني"
            rules={[
              { required: true, message: "البريد الإلكتروني مطلوب" },
              { type: "email", message: "صيغة البريد الإلكتروني غير صحيحة" },
            ]}
          >
            <Input placeholder="admin@example.com" />
          </Form.Item>
          <Form.Item
            name="password"
            label="كلمة المرور"
            rules={[{ required: true, message: "كلمة المرور مطلوبة" }]}
          >
            <Input.Password placeholder="••••••••" />
          </Form.Item>
          <Button htmlType="submit" type="primary" block size="large">
            دخول
          </Button>
        </Form>
      </Card>
    </div>
  );
}
