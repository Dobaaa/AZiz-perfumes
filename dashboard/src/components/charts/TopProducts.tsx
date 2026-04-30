import { Bar, BarChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { Card, Typography } from "antd";
import type { TopProductPoint } from "../../types";

const { Title } = Typography;

type TopProductsProps = {
  data: TopProductPoint[];
};

function formatEGP(value: number) {
  return new Intl.NumberFormat("ar-EG", { style: "currency", currency: "EGP", maximumFractionDigits: 0 }).format(value);
}

export default function TopProducts({ data }: TopProductsProps) {
  return (
    <Card>
      <Title level={5} style={{ marginTop: 0 }}>
        أعلى 5 منتجات مبيعًا
      </Title>
      <div style={{ width: "100%", height: 320 }}>
        <ResponsiveContainer>
          <BarChart data={data}>
            <XAxis dataKey="productName" />
            <YAxis tickFormatter={(v) => `${v}`} />
            <Tooltip formatter={(value) => formatEGP(Number(value))} />
            <Bar dataKey="revenue" fill="#e94560" radius={[6, 6, 0, 0]} />
          </BarChart>
        </ResponsiveContainer>
      </div>
    </Card>
  );
}
