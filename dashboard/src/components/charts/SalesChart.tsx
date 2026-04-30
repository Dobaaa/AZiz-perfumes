import { Card, Typography } from "antd";
import { Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import type { SalesChartPoint } from "../../types";

const { Title } = Typography;

type SalesChartProps = {
  data: SalesChartPoint[];
};

function formatEGP(value: number) {
  return new Intl.NumberFormat("ar-EG", { style: "currency", currency: "EGP", maximumFractionDigits: 0 }).format(value);
}

export default function SalesChart({ data }: SalesChartProps) {
  return (
    <Card>
      <Title level={5} style={{ marginTop: 0 }}>
        المبيعات اليومية (آخر 30 يوم)
      </Title>
      <div style={{ width: "100%", height: 320 }}>
        <ResponsiveContainer>
          <LineChart data={data}>
            <XAxis dataKey="date" />
            <YAxis tickFormatter={(v) => `${v}`} />
            <Tooltip formatter={(value) => formatEGP(Number(value))} />
            <Line type="monotone" dataKey="revenue" stroke="#1a1a2e" strokeWidth={3} dot={false} />
          </LineChart>
        </ResponsiveContainer>
      </div>
    </Card>
  );
}
