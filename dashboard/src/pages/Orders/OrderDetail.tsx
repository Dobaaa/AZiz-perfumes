import { Descriptions, Drawer, Select, Space, Table, Tag, Typography } from "antd";
import type { ColumnsType } from "antd/es/table";
import type { Order, OrderItem, OrderStatus } from "../../types";

const { Text } = Typography;

type OrderDetailProps = {
  open: boolean;
  order: Order | null;
  loading?: boolean;
  onClose: () => void;
  onStatusChange: (status: OrderStatus) => void;
};

const statusOptions: { label: string; value: OrderStatus }[] = [
  { label: "قيد الانتظار", value: "PENDING" },
  { label: "تم التأكيد", value: "CONFIRMED" },
  { label: "قيد المعالجة", value: "PROCESSING" },
  { label: "تم الشحن", value: "SHIPPED" },
  { label: "تم التسليم", value: "DELIVERED" },
  { label: "ملغي", value: "CANCELLED" },
];

const statusColor: Record<OrderStatus, string> = {
  PENDING: "orange",
  CONFIRMED: "blue",
  PROCESSING: "cyan",
  SHIPPED: "purple",
  DELIVERED: "green",
  CANCELLED: "red",
};

const columns: ColumnsType<OrderItem> = [
  {
    title: "المنتج",
    dataIndex: "productNameAr",
    key: "productNameAr",
  },
  {
    title: "الكمية",
    dataIndex: "quantity",
    key: "quantity",
  },
  {
    title: "سعر الوحدة",
    dataIndex: "unitPrice",
    key: "unitPrice",
    render: (value: number) =>
      new Intl.NumberFormat("ar-EG", { style: "currency", currency: "EGP", maximumFractionDigits: 0 }).format(value),
  },
  {
    title: "الإجمالي",
    dataIndex: "totalPrice",
    key: "totalPrice",
    render: (value: number) =>
      new Intl.NumberFormat("ar-EG", { style: "currency", currency: "EGP", maximumFractionDigits: 0 }).format(value),
  },
];

export default function OrderDetail({ open, order, loading, onClose, onStatusChange }: OrderDetailProps) {
  return (
    <Drawer
      title={order ? `تفاصيل الطلب ${order.orderNumber}` : "تفاصيل الطلب"}
      open={open}
      onClose={onClose}
      width={760}
      destroyOnClose
    >
      {!order ? null : (
        <Space direction="vertical" size={16} style={{ width: "100%" }}>
          <Descriptions bordered size="small" column={1}>
            <Descriptions.Item label="اسم العميل">{order.customerName}</Descriptions.Item>
            <Descriptions.Item label="الحالة">
              <Tag color={statusColor[order.status]}>{order.status}</Tag>
            </Descriptions.Item>
            <Descriptions.Item label="حالة الدفع">{order.paymentStatus}</Descriptions.Item>
            <Descriptions.Item label="العنوان">
              {order.shippingAddress ? (
                <Text>
                  {order.shippingAddress.governorate} - {order.shippingAddress.city} - {order.shippingAddress.street}
                </Text>
              ) : (
                "-"
              )}
            </Descriptions.Item>
          </Descriptions>

          <Space>
            <Text strong>تحديث الحالة:</Text>
            <Select<OrderStatus>
              value={order.status}
              style={{ minWidth: 220 }}
              options={statusOptions}
              onChange={onStatusChange}
              loading={loading}
            />
          </Space>

          <Table<OrderItem> rowKey={(item) => `${item.productId}-${item.quantity}`} pagination={false} columns={columns} dataSource={order.items} />
        </Space>
      )}
    </Drawer>
  );
}
