import { DatePicker, Input, Select, Space, Table, Tag, message } from "antd";
import type { ColumnsType } from "antd/es/table";
import { useMemo, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import dayjs, { Dayjs } from "dayjs";
import type { Order, OrderStatus } from "../../types";
import { getAdminOrders, getOrderById, updateOrderStatus } from "../../services/orders.service";
import OrderDetail from "./OrderDetail";

const statusColor: Record<OrderStatus, string> = {
  PENDING: "orange",
  CONFIRMED: "blue",
  PROCESSING: "cyan",
  SHIPPED: "purple",
  DELIVERED: "green",
  CANCELLED: "red",
};

export default function OrdersListPage() {
  const queryClient = useQueryClient();
  const [page, setPage] = useState(1);
  const [size, setSize] = useState(20);
  const [status, setStatus] = useState<OrderStatus | undefined>();
  const [orderSearch, setOrderSearch] = useState("");
  const [dateRange, setDateRange] = useState<[Dayjs | null, Dayjs | null] | null>(null);
  const [selectedOrderId, setSelectedOrderId] = useState<string | null>(null);

  const ordersQuery = useQuery({
    queryKey: [
      "admin-orders",
      page,
      size,
      status,
      dateRange?.[0]?.format("YYYY-MM-DD"),
      dateRange?.[1]?.format("YYYY-MM-DD"),
    ],
    queryFn: () =>
      getAdminOrders({
        page: page - 1,
        size,
        status,
        dateFrom: dateRange?.[0]?.format("YYYY-MM-DD"),
        dateTo: dateRange?.[1]?.format("YYYY-MM-DD"),
      }),
  });

  const orderDetailQuery = useQuery({
    queryKey: ["order-detail", selectedOrderId],
    queryFn: () => getOrderById(selectedOrderId as string),
    enabled: Boolean(selectedOrderId),
  });

  const updateStatusMutation = useMutation({
    mutationFn: ({ id, newStatus }: { id: string; newStatus: OrderStatus }) => updateOrderStatus(id, newStatus),
    onSuccess: async () => {
      message.success("تم تحديث حالة الطلب");
      await queryClient.invalidateQueries({ queryKey: ["admin-orders"] });
      await queryClient.invalidateQueries({ queryKey: ["order-detail", selectedOrderId] });
    },
    onError: () => message.error("فشل تحديث حالة الطلب"),
  });

  const rows = useMemo(() => {
    const raw = ordersQuery.data?.content ?? [];
    if (!orderSearch.trim()) return raw;
    return raw.filter((order) => order.orderNumber.toLowerCase().includes(orderSearch.toLowerCase()));
  }, [orderSearch, ordersQuery.data?.content]);

  const columns: ColumnsType<Order> = [
    {
      title: "رقم الطلب",
      dataIndex: "orderNumber",
      key: "orderNumber",
    },
    {
      title: "العميل",
      dataIndex: "customerName",
      key: "customerName",
    },
    {
      title: "المبلغ",
      dataIndex: "totalAmount",
      key: "totalAmount",
      render: (value: number) =>
        new Intl.NumberFormat("ar-EG", { style: "currency", currency: "EGP", maximumFractionDigits: 0 }).format(value),
    },
    {
      title: "الحالة",
      dataIndex: "status",
      key: "status",
      render: (value: OrderStatus) => <Tag color={statusColor[value]}>{value}</Tag>,
    },
    {
      title: "طريقة الدفع",
      dataIndex: "paymentMethod",
      key: "paymentMethod",
    },
    {
      title: "التاريخ",
      dataIndex: "createdAt",
      key: "createdAt",
      render: (value: string) => dayjs(value).format("YYYY-MM-DD HH:mm"),
    },
    {
      title: "الإجراءات",
      key: "actions",
      render: (_, record) => (
        <a
          onClick={(event) => {
            event.preventDefault();
            setSelectedOrderId(record.id);
          }}
        >
          عرض التفاصيل
        </a>
      ),
    },
  ];

  return (
    <>
      <Space style={{ width: "100%", justifyContent: "space-between", marginBottom: 12 }} wrap>
        <Space wrap>
          <Input.Search
            allowClear
            placeholder="ابحث برقم الطلب"
            style={{ width: 240 }}
            value={orderSearch}
            onChange={(event) => setOrderSearch(event.target.value)}
          />
          <Select<OrderStatus>
            allowClear
            placeholder="الحالة"
            style={{ width: 180 }}
            value={status}
            onChange={(value) => setStatus(value)}
            options={[
              { value: "PENDING", label: "قيد الانتظار" },
              { value: "CONFIRMED", label: "تم التأكيد" },
              { value: "PROCESSING", label: "قيد المعالجة" },
              { value: "SHIPPED", label: "تم الشحن" },
              { value: "DELIVERED", label: "تم التسليم" },
              { value: "CANCELLED", label: "ملغي" },
            ]}
          />
          <DatePicker.RangePicker
            value={dateRange}
            onChange={(range) => {
              setDateRange((range ?? null) as [Dayjs | null, Dayjs | null] | null);
              setPage(1);
            }}
          />
        </Space>
      </Space>

      <Table<Order>
        rowKey="id"
        columns={columns}
        dataSource={rows}
        loading={ordersQuery.isLoading}
        pagination={{
          current: page,
          pageSize: size,
          total: ordersQuery.data?.totalElements ?? 0,
          showSizeChanger: true,
          onChange: (nextPage, nextSize) => {
            setPage(nextPage);
            setSize(nextSize);
          },
        }}
      />

      <OrderDetail
        open={Boolean(selectedOrderId)}
        order={orderDetailQuery.data ?? null}
        loading={updateStatusMutation.isPending || orderDetailQuery.isLoading}
        onClose={() => setSelectedOrderId(null)}
        onStatusChange={(nextStatus) => {
          if (!selectedOrderId) return;
          updateStatusMutation.mutate({ id: selectedOrderId, newStatus: nextStatus });
        }}
      />
    </>
  );
}
