import { useState } from "react";
import { Button, Form, Input, InputNumber, Modal, Select, Space, Tabs, Upload, message } from "antd";
import type { UploadFile } from "antd";
import type { Product, ProductPayload } from "../../types";

type ProductFormValues = {
  nameAr: string;
  nameEn: string;
  descriptionAr: string;
  descriptionEn: string;
  categoryId: string;
  price: number;
  salePrice?: number;
  stockQuantity: number;
  sku: string;
  active: boolean;
  featured: boolean;
};

type ProductFormProps = {
  open: boolean;
  onClose: () => void;
  onSubmit: (payload: ProductPayload) => Promise<void>;
  initialProduct?: Product | null;
  categoryOptions: { label: string; value: string }[];
  existingSkus: string[];
  loading?: boolean;
};

const MAX_FILES = 5;
const ALLOWED_TYPES = ["image/jpeg", "image/png", "image/webp"];

export default function ProductForm({
  open,
  onClose,
  onSubmit,
  initialProduct,
  categoryOptions,
  existingSkus,
  loading,
}: ProductFormProps) {
  const [form] = Form.useForm<ProductFormValues>();
  const [files, setFiles] = useState<UploadFile[]>([]);

  const resetFromInitial = () => {
    form.setFieldsValue({
      nameAr: initialProduct?.nameAr ?? "",
      nameEn: initialProduct?.nameEn ?? "",
      descriptionAr: initialProduct?.descriptionAr ?? "",
      descriptionEn: initialProduct?.descriptionEn ?? "",
      categoryId: initialProduct?.categoryId ?? "",
      price: initialProduct?.price ?? undefined,
      salePrice: initialProduct?.salePrice ?? undefined,
      stockQuantity: initialProduct?.stockQuantity ?? 0,
      sku: initialProduct?.sku ?? "",
      active: initialProduct?.active ?? true,
      featured: initialProduct?.featured ?? false,
    });
    setFiles(
      (initialProduct?.images ?? []).map((url, index) => ({
        uid: `existing-${index}`,
        name: `image-${index + 1}.webp`,
        status: "done",
        url,
      }))
    );
  };

  const currentSkus = (() => {
    if (!initialProduct?.sku) return existingSkus;
    return existingSkus.filter((sku) => sku !== initialProduct.sku);
  })();

  const moveFile = (index: number, direction: -1 | 1) => {
    setFiles((prev) => {
      const nextIndex = index + direction;
      if (nextIndex < 0 || nextIndex >= prev.length) return prev;
      const copied = [...prev];
      const [item] = copied.splice(index, 1);
      copied.splice(nextIndex, 0, item);
      return copied;
    });
  };

  const submit = async () => {
    const values = await form.validateFields();
    const imageUrls = files.map((file, index) => file.url ?? `local://${file.name}-${index}`);

    await onSubmit({
      ...values,
      salePrice: values.salePrice ?? null,
      images: imageUrls,
    });
    form.resetFields();
    setFiles([]);
  };

  return (
    <Modal
      title={initialProduct ? "تعديل المنتج" : "إضافة منتج جديد"}
      open={open}
      afterOpenChange={(nextOpen) => {
        if (nextOpen) resetFromInitial();
      }}
      onCancel={() => {
        onClose();
      }}
      onOk={submit}
      okText={initialProduct ? "حفظ التعديل" : "إنشاء"}
      cancelText="إلغاء"
      confirmLoading={loading}
      width={860}
      destroyOnClose
    >
      <Form form={form} layout="vertical" requiredMark={false}>
        <Tabs
          items={[
            {
              key: "ar",
              label: "المحتوى العربي",
              children: (
                <Space direction="vertical" size={12} style={{ width: "100%" }}>
                  <Form.Item name="nameAr" label="اسم المنتج (عربي)" rules={[{ required: true, message: "الحقل مطلوب" }]}>
                    <Input />
                  </Form.Item>
                  <Form.Item
                    name="descriptionAr"
                    label="الوصف (عربي)"
                    rules={[{ required: true, message: "الحقل مطلوب" }]}
                  >
                    <Input.TextArea rows={4} />
                  </Form.Item>
                </Space>
              ),
            },
            {
              key: "en",
              label: "English Content",
              children: (
                <Space direction="vertical" size={12} style={{ width: "100%" }}>
                  <Form.Item name="nameEn" label="Product Name (EN)" rules={[{ required: true, message: "Required" }]}>
                    <Input />
                  </Form.Item>
                  <Form.Item name="descriptionEn" label="Description (EN)" rules={[{ required: true, message: "Required" }]}>
                    <Input.TextArea rows={4} />
                  </Form.Item>
                </Space>
              ),
            },
          ]}
        />

        <div style={{ display: "grid", gridTemplateColumns: "repeat(2, minmax(0,1fr))", gap: 12 }}>
          <Form.Item name="categoryId" label="الفئة" rules={[{ required: true, message: "الفئة مطلوبة" }]}>
            <Select options={categoryOptions} placeholder="اختر الفئة" />
          </Form.Item>
          <Form.Item
            name="sku"
            label="SKU"
            rules={[
              { required: true, message: "SKU مطلوب" },
              {
                validator: (_, value) => {
                  if (!value || !currentSkus.includes(value)) return Promise.resolve();
                  return Promise.reject(new Error("هذا SKU مستخدم بالفعل"));
                },
              },
            ]}
          >
            <Input />
          </Form.Item>
          <Form.Item name="price" label="السعر" rules={[{ required: true, message: "السعر مطلوب" }]}>
            <InputNumber min={0.01} style={{ width: "100%" }} />
          </Form.Item>
          <Form.Item
            name="salePrice"
            label="سعر البيع"
            dependencies={["price"]}
            rules={[
              ({ getFieldValue }) => ({
                validator(_, value) {
                  const price = getFieldValue("price");
                  if (!value || !price || value < price) return Promise.resolve();
                  return Promise.reject(new Error("سعر البيع يجب أن يكون أقل من السعر الأساسي"));
                },
              }),
            ]}
          >
            <InputNumber min={0} style={{ width: "100%" }} />
          </Form.Item>
          <Form.Item name="stockQuantity" label="المخزون" rules={[{ required: true, message: "المخزون مطلوب" }]}>
            <InputNumber min={0} style={{ width: "100%" }} />
          </Form.Item>
        </div>

        <Form.Item label="صور المنتج">
          <Upload
            listType="picture-card"
            fileList={files}
            beforeUpload={(file) => {
              if (!ALLOWED_TYPES.includes(file.type)) {
                message.error("يسمح فقط بصيغ JPG/PNG/WebP");
                return Upload.LIST_IGNORE;
              }
              if (files.length >= MAX_FILES) {
                message.error("الحد الأقصى 5 صور");
                return Upload.LIST_IGNORE;
              }
              return false;
            }}
            onChange={({ fileList }) => {
              const mapped = fileList.slice(0, MAX_FILES).map((item) => {
                if (!item.url && item.originFileObj) {
                  return {
                    ...item,
                    url: URL.createObjectURL(item.originFileObj),
                  };
                }
                return item;
              });
              setFiles(mapped);
            }}
            onRemove={(file) => {
              setFiles((prev) => prev.filter((f) => f.uid !== file.uid));
            }}
          >
            {files.length >= MAX_FILES ? null : "رفع"}
          </Upload>

          <Space direction="vertical" style={{ width: "100%", marginTop: 8 }}>
            {files.map((file, index) => (
              <Space key={file.uid}>
                <span>{file.name}</span>
                <Button size="small" onClick={() => moveFile(index, -1)} disabled={index === 0}>
                  لأعلى
                </Button>
                <Button size="small" onClick={() => moveFile(index, 1)} disabled={index === files.length - 1}>
                  لأسفل
                </Button>
              </Space>
            ))}
          </Space>
        </Form.Item>
      </Form>
    </Modal>
  );
}
