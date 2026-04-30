import { Card, Col, DatePicker, Row, Statistic, Typography } from "antd";
import { useQuery } from "@tanstack/react-query";
import dayjs, { Dayjs } from "dayjs";
import { useMemo, useState } from "react";
import SalesChart from "../components/charts/SalesChart";
import TopProducts from "../components/charts/TopProducts";
import { getAnalyticsSummary, getSalesChart, getTopProducts } from "../services/analytics.service";

const { Title, Text } = Typography;

function formatEGP(value: number) {
  return new Intl.NumberFormat("ar-EG", { style: "currency", currency: "EGP", maximumFractionDigits: 0 }).format(value);
}

export default function DashboardPage() {
  const [dateRange, setDateRange] = useState<[Dayjs | null, Dayjs | null] | null>(null);

  const dateFrom = dateRange?.[0]?.format("YYYY-MM-DD");
  const dateTo = dateRange?.[1]?.format("YYYY-MM-DD");

  const summaryQuery = useQuery({
    queryKey: ["analytics-summary", dateFrom, dateTo],
    queryFn: () => getAnalyticsSummary(dateFrom, dateTo),
    refetchInterval: 5 * 60 * 1000,
  });

  const salesQuery = useQuery({
    queryKey: ["analytics-sales-chart", dateFrom, dateTo],
    queryFn: () => getSalesChart(dateFrom, dateTo),
    refetchInterval: 5 * 60 * 1000,
  });

  const topProductsQuery = useQuery({
    queryKey: ["analytics-top-products", dateFrom, dateTo],
    queryFn: () => getTopProducts(dateFrom, dateTo),
    refetchInterval: 5 * 60 * 1000,
  });

  const summary = summaryQuery.data ?? {
    totalSales: 0,
    totalOrders: 0,
    newCustomers: 0,
    avgOrderValue: 0,
  };

  const isLoading = summaryQuery.isLoading || salesQuery.isLoading || topProductsQuery.isLoading;

  const salesData = useMemo(() => salesQuery.data ?? [], [salesQuery.data]);
  const topData = useMemo(() => topProductsQuery.data ?? [], [topProductsQuery.data]);

  return (
    <div style={{ display: "grid", gap: 16 }}>
      <Row justify="space-between" align="middle">
        <Col>
          <Title level={3} style={{ margin: 0 }}>
            لوحة التحكم
          </Title>
          <Text type="secondary">ملخص المبيعات والطلبات لحظيًا</Text>
        </Col>
        <Col>
          <DatePicker.RangePicker
            value={dateRange}
            onChange={(range) => setDateRange((range ?? null) as [Dayjs | null, Dayjs | null] | null)}
            maxDate={dayjs()}
          />
        </Col>
      </Row>

      <Row gutter={[12, 12]}>
        <Col xs={24} sm={12} lg={6}>
          <Card loading={isLoading}>
            <Statistic title="إجمالي المبيعات" value={formatEGP(summary.totalSales)} />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card loading={isLoading}>
            <Statistic title="عدد الطلبات" value={summary.totalOrders} />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card loading={isLoading}>
            <Statistic title="عملاء جدد" value={summary.newCustomers} />
          </Card>
        </Col>
        <Col xs={24} sm={12} lg={6}>
          <Card loading={isLoading}>
            <Statistic title="متوسط قيمة الطلب" value={formatEGP(summary.avgOrderValue)} />
          </Card>
        </Col>
      </Row>

      <Row gutter={[12, 12]}>
        <Col xs={24} xl={16}>
          <SalesChart data={salesData} />
        </Col>
        <Col xs={24} xl={8}>
          <TopProducts data={topData} />
        </Col>
      </Row>
    </div>
  );
}
