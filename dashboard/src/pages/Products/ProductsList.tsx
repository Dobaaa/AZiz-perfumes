import { useEffect, useMemo, useState } from "react";
import { Button, Input, Popconfirm, Select, Space, Switch, Table, Tag, message } from "antd";
import type { ColumnsType } from "antd/es/table";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import ProductForm from "./ProductForm";
import { createProduct, deleteProduct, getProducts, updateProduct } from "../../services/products.service";
import type { Product, ProductPayload } from "../../types";

export default function ProductsListPage() {
  const queryClient = useQueryClient();
  const [page, setPage] = useState(1);
  const [size, setSize] = useState(20);
  const [searchInput, setSearchInput] = useState("");
  const [search, setSearch] = useState("");
  const [category, setCategory] = useState<string | undefined>(undefined);
  const [sort, setSort] = useState<string | undefined>(undefined);
  const [selectedRowKeys, setSelectedRowKeys] = useState<React.Key[]>([]);
  const [formOpen, setFormOpen] = useState(false);
  const [editing, setEditing] = useState<Product | null>(null);

  useEffect(() => {
    const timer = setTimeout(() => setSearch(searchInput.trim()), 300);
    return () => clearTimeout(timer);
  }, [searchInput]);

  const productsQuery = useQuery({
    queryKey: ["products", page, size, search, category, sort],
    queryFn: () =>
      getProducts({
        page: page - 1,
        size,
        search: search || undefined,
        category,
        sort,
      }),
  });

  const createMutation = useMutation({
    mutationFn: createProduct,
    onSuccess: async () => {
      message.success("تم إنشاء المنتج بنجاح");
      setFormOpen(false);
      setEditing(null);
      await queryClient.invalidateQueries({ queryKey: ["products"] });
    },
    onError: () => message.error("فشل إنشاء المنتج"),
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, payload }: { id: string; payload: ProductPayload }) => updateProduct(id, payload),
    onSuccess: async () => {
      message.success("تم تحديث المنتج");
      setFormOpen(false);
      setEditing(null);
      await queryClient.invalidateQueries({ queryKey: ["products"] });
    },
    onError: () => message.error("فشل تحديث المنتج"),
  });

  const deleteMutation = useMutation({
    mutationFn: deleteProduct,
    onSuccess: async () => {
      message.success("تم حذف المنتج");
      await queryClient.invalidateQueries({ queryKey: ["products"] });
    },
    onError: () => message.error("فشل حذف المنتج"),
  });

  const products = useMemo(() => productsQuery.data?.content ?? [], [productsQuery.data?.content]);
  const total = productsQuery.data?.totalElements ?? 0;

  const categoryOptions = useMemo(() => {
    const unique = [...new Set(products.map((p) => p.categorySlug).filter(Boolean))];
    return unique.map((slug) => ({ label: slug, value: slug }));
  }, [products]);

  const existingSkus = useMemo(() => products.map((p) => p.sku), [products]);

  const toPayload = (product: Product, activeOverride?: boolean): ProductPayload => ({
    nameAr: product.nameAr,
    nameEn: product.nameEn,
    descriptionAr: product.descriptionAr,
    descriptionEn: product.descriptionEn,
    price: product.price,
    salePrice: product.salePrice,
    stockQuantity: product.stockQuantity,
    sku: product.sku,
    categoryId: product.categoryId,
    active: activeOverride ?? product.active,
    featured: product.featured,
    images: product.images,
  });

  const columns: ColumnsType<Product> = [
    {
      title: "الاسم",
      dataIndex: "nameAr",
      key: "nameAr",
      render: (_, record) => (
        <div>
          <div style={{ fontWeight: 600 }}>{record.nameAr}</div>
          <div style={{ color: "#98a2b3", fontSize: 12 }}>{record.nameEn}</div>
        </div>
      ),
    },
    {
      title: "الفئة",
      dataIndex: "categorySlug",
      key: "categorySlug",
    },
    {
      title: "السعر",
      dataIndex: "price",
      key: "price",
      sorter: true,
      render: (value: number) => `${value} ج.م`,
    },
    {
      title: "المخزون",
      dataIndex: "stockQuantity",
      key: "stockQuantity",
      sorter: true,
    },
    {
      title: "الحالة",
      dataIndex: "active",
      key: "active",
      render: (active: boolean, record) => (
        <Space>
          <Tag color={active ? "green" : "default"}>{active ? "مفعّل" : "موقوف"}</Tag>
          <Switch
            checked={active}
            onChange={(next) =>
              updateMutation.mutate({
                id: record.id,
                payload: toPayload(record, next),
              })
            }
          />
        </Space>
      ),
    },
    {
      title: "الإجراءات",
      key: "actions",
      render: (_, record) => (
        <Space>
          <Button
            size="small"
            onClick={() => {
              setEditing(record);
              setFormOpen(true);
            }}
          >
            تعديل
          </Button>
          <Popconfirm
            title="تأكيد الحذف"
            description="هل أنت متأكد من حذف المنتج؟"
            okText="حذف"
            cancelText="إلغاء"
            onConfirm={() => deleteMutation.mutate(record.id)}
          >
            <Button size="small" danger>
              حذف
            </Button>
          </Popconfirm>
        </Space>
      ),
    },
  ];

  return (
    <div>
      <Space style={{ width: "100%", justifyContent: "space-between", marginBottom: 12 }} wrap>
        <Space wrap>
          <Input.Search
            allowClear
            placeholder="ابحث بالاسم..."
            style={{ width: 260 }}
            onChange={(event) => {
              setSearchInput(event.target.value);
              setPage(1);
            }}
          />
          <Select
            allowClear
            placeholder="تصفية حسب الفئة"
            style={{ width: 180 }}
            options={categoryOptions}
            value={category}
            onChange={(value) => {
              setCategory(value);
              setPage(1);
            }}
          />
          <Select
            allowClear
            placeholder="ترتيب"
            style={{ width: 200 }}
            value={sort}
            onChange={(value) => {
              setSort(value);
              setPage(1);
            }}
            options={[
              { value: "price_asc", label: "السعر: تصاعدي" },
              { value: "price_desc", label: "السعر: تنازلي" },
            ]}
          />
        </Space>
        <Space>
          <Button
            disabled={selectedRowKeys.length === 0}
            onClick={async () => {
              const selected = products.filter((p) => selectedRowKeys.includes(p.id));
              await Promise.all(
                selected.map((p) =>
                  updateMutation.mutateAsync({ id: p.id, payload: toPayload(p, true) })
                )
              );
              message.success("تم تفعيل العناصر المحددة");
              setSelectedRowKeys([]);
            }}
          >
            تفعيل المحدد
          </Button>
          <Button
            danger
            disabled={selectedRowKeys.length === 0}
            onClick={async () => {
              await Promise.all(selectedRowKeys.map((id) => deleteMutation.mutateAsync(String(id))));
              message.success("تم حذف العناصر المحددة");
              setSelectedRowKeys([]);
            }}
          >
            حذف المحدد
          </Button>
          <Button
            type="primary"
            onClick={() => {
              setEditing(null);
              setFormOpen(true);
            }}
          >
            إضافة منتج
          </Button>
        </Space>
      </Space>

      <Table<Product>
        rowKey="id"
        loading={productsQuery.isLoading}
        dataSource={products}
        columns={columns}
        rowSelection={{
          selectedRowKeys,
          onChange: (keys) => setSelectedRowKeys(keys),
        }}
        pagination={{
          current: page,
          pageSize: size,
          total,
          showSizeChanger: true,
          onChange: (nextPage, nextSize) => {
            setPage(nextPage);
            setSize(nextSize);
          },
        }}
      />

      <ProductForm
        open={formOpen}
        onClose={() => {
          setFormOpen(false);
          setEditing(null);
        }}
        initialProduct={editing}
        categoryOptions={categoryOptions}
        existingSkus={existingSkus}
        loading={createMutation.isPending || updateMutation.isPending}
        onSubmit={async (payload) => {
          if (editing) {
            await updateMutation.mutateAsync({ id: editing.id, payload });
          } else {
            await createMutation.mutateAsync(payload);
          }
        }}
      />
    </div>
  );
}
