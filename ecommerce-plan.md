# 🛒 خطة مشروع الإيكومرس العربي - مصر

## نظرة عامة على المشروع
**اسم المشروع:** منصة إيكومرس عربية متكاملة  
**السوق المستهدف:** مصر  
**الهدف:** منصة سريعة، آمنة، SEO-optimized تدعم عدد كبير من المستخدمين

---

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────┐
│          CLIENT LAYER                        │
│  Next.js 15 (SSR/SSG/ISR) + TypeScript      │
│  → Product Pages (Static)                   │
│  → Category Pages (ISR)                     │
│  → Cart / Checkout (CSR)                    │
└──────────────┬──────────────────────────────┘
               │ REST API / HTTP
┌──────────────▼──────────────────────────────┐
│          API LAYER                           │
│  Spring Boot 3 + Java 21                    │
│  → Products Service                         │
│  → Orders Service                           │
│  → Auth Service (JWT)                       │
│  → Payment Service                          │
└──────┬───────────────┬───────────────────────┘
       │               │
┌──────▼──────┐ ┌──────▼──────────────────────┐
│ PostgreSQL  │ │  Redis                       │
│ (Main DB)   │ │  (Sessions / Cache / Cart)   │
└─────────────┘ └─────────────────────────────┘
               │
┌──────────────▼──────────────────────────────┐
│       PAYMENT GATEWAY                        │
│   Paymob / Fawry (Egypt)                    │
└─────────────────────────────────────────────┘
               │
┌──────────────▼──────────────────────────────┐
│       ADMIN DASHBOARD                        │
│   React 18 + Vite + TypeScript              │
│   → Sales Analytics                         │
│   → Product Management                      │
│   → Order Management                        │
└─────────────────────────────────────────────┘
```

---

## 🧰 التقنيات المستخدمة

### Frontend (Customer-Facing)
| التقنية | الإصدار | السبب |
|---------|---------|-------|
| Next.js | 15.x | SSR/SSG/ISR → SEO مثالي |
| TypeScript | 5.x | Type safety + توسع أسهل |
| Tailwind CSS | 3.x | سرعة في التطوير |
| Zustand | 4.x | State management خفيف |
| React Query (TanStack) | 5.x | Server state + caching |
| next-i18next | - | دعم اللغة العربية RTL |

### Backend (API)
| التقنية | الإصدار | السبب |
|---------|---------|-------|
| Java | 21 LTS | مستقر + أداء عالي |
| Spring Boot | 3.2 | Enterprise-grade framework |
| Spring Security | 6.x | JWT Auth + RBAC |
| Spring Data JPA | - | ORM مع Hibernate |
| PostgreSQL | 16 | Main database |
| Redis | 7.x | Caching + Sessions |
| Flyway | - | Database migrations |

### Admin Dashboard
| التقنية | الإصدار | السبب |
|---------|---------|-------|
| React | 18.x | Component-based |
| Vite | 5.x | سريع في التطوير |
| TypeScript | 5.x | Type safety |
| Recharts | - | Sales charts |
| React Query | 5.x | Data fetching |
| Ant Design | - | UI Components جاهزة |

---

## 📁 هيكل المجلدات

### Frontend (Next.js)
```
frontend/
├── app/
│   ├── (store)/                    # Customer routes
│   │   ├── page.tsx                # Home page
│   │   ├── products/
│   │   │   ├── page.tsx            # Products listing
│   │   │   └── [slug]/
│   │   │       └── page.tsx        # Product detail
│   │   ├── categories/
│   │   │   └── [slug]/
│   │   │       └── page.tsx        # Category page
│   │   ├── cart/
│   │   │   └── page.tsx
│   │   └── checkout/
│   │       └── page.tsx
│   └── layout.tsx                  # Root layout
├── components/
│   ├── ui/                         # Reusable components
│   ├── product/                    # Product components
│   ├── cart/                       # Cart components
│   └── layout/                     # Header, Footer, Nav
├── lib/
│   ├── api/                        # API clients
│   ├── hooks/                      # Custom hooks
│   └── utils/                      # Helpers
├── store/                          # Zustand stores
├── types/                          # TypeScript types
├── public/
│   └── locales/                    # Arabic translations
├── next.config.ts
├── tailwind.config.ts
└── package.json
```

### Backend (Spring Boot)
```
backend/
├── src/
│   └── main/
│       ├── java/com/ecommerce/
│       │   ├── EcommerceApplication.java
│       │   ├── config/
│       │   │   ├── SecurityConfig.java
│       │   │   ├── RedisConfig.java
│       │   │   └── CorsConfig.java
│       │   ├── modules/
│       │   │   ├── auth/
│       │   │   │   ├── AuthController.java
│       │   │   │   ├── AuthService.java
│       │   │   │   └── dto/
│       │   │   ├── product/
│       │   │   │   ├── ProductController.java
│       │   │   │   ├── ProductService.java
│       │   │   │   ├── ProductRepository.java
│       │   │   │   └── dto/
│       │   │   ├── order/
│       │   │   │   ├── OrderController.java
│       │   │   │   ├── OrderService.java
│       │   │   │   └── dto/
│       │   │   ├── category/
│       │   │   ├── payment/
│       │   │   │   ├── PaymobService.java
│       │   │   │   └── PaymentController.java
│       │   │   └── user/
│       │   └── shared/
│       │       ├── exception/
│       │       ├── response/
│       │       └── util/
│       └── resources/
│           ├── application.yml
│           ├── application-dev.yml
│           ├── application-prod.yml
│           └── db/migration/       # Flyway migrations
├── Dockerfile
└── pom.xml
```

### Admin Dashboard
```
dashboard/
├── src/
│   ├── pages/
│   │   ├── Dashboard.tsx           # Main stats
│   │   ├── Products/               # CRUD products
│   │   ├── Orders/                 # Order management
│   │   ├── Categories/
│   │   └── Analytics/              # Sales charts
│   ├── components/
│   ├── services/                   # API calls
│   ├── store/
│   └── types/
├── vite.config.ts
└── package.json
```

---

## 📦 Dependencies الكاملة

### Frontend - package.json
```json
{
  "dependencies": {
    "next": "^15.0.0",
    "react": "^18.3.0",
    "react-dom": "^18.3.0",
    "typescript": "^5.0.0",
    "tailwindcss": "^3.4.0",
    "zustand": "^4.5.0",
    "@tanstack/react-query": "^5.0.0",
    "next-i18next": "^15.0.0",
    "axios": "^1.7.0",
    "react-hook-form": "^7.0.0",
    "zod": "^3.23.0",
    "@hookform/resolvers": "^3.0.0",
    "lucide-react": "^0.400.0",
    "swiper": "^11.0.0",
    "next-seo": "^6.0.0",
    "sharp": "^0.33.0"
  },
  "devDependencies": {
    "@types/node": "^20.0.0",
    "@types/react": "^18.0.0",
    "eslint": "^8.0.0",
    "eslint-config-next": "^15.0.0",
    "postcss": "^8.0.0",
    "autoprefixer": "^10.0.0"
  }
}
```

### Backend - pom.xml (dependencies)
```xml
<dependencies>
  <!-- Spring Boot Starters -->
  <dependency>spring-boot-starter-web</dependency>
  <dependency>spring-boot-starter-data-jpa</dependency>
  <dependency>spring-boot-starter-security</dependency>
  <dependency>spring-boot-starter-validation</dependency>
  <dependency>spring-boot-starter-data-redis</dependency>
  <dependency>spring-boot-starter-cache</dependency>
  
  <!-- Database -->
  <dependency>postgresql (runtime)</dependency>
  <dependency>flyway-core</dependency>
  
  <!-- JWT -->
  <dependency>jjwt-api 0.12.x</dependency>
  <dependency>jjwt-impl 0.12.x</dependency>
  <dependency>jjwt-jackson 0.12.x</dependency>
  
  <!-- Utilities -->
  <dependency>lombok</dependency>
  <dependency>mapstruct</dependency>
  <dependency>springdoc-openapi-starter-webmvc-ui</dependency>
  
  <!-- HTTP Client for Paymob -->
  <dependency>spring-boot-starter-webflux</dependency>
</dependencies>
```

### Dashboard - package.json
```json
{
  "dependencies": {
    "react": "^18.3.0",
    "react-dom": "^18.3.0",
    "typescript": "^5.0.0",
    "antd": "^5.0.0",
    "@ant-design/icons": "^5.0.0",
    "recharts": "^2.12.0",
    "@tanstack/react-query": "^5.0.0",
    "axios": "^1.7.0",
    "react-router-dom": "^6.0.0",
    "dayjs": "^1.11.0",
    "zustand": "^4.5.0"
  },
  "devDependencies": {
    "vite": "^5.0.0",
    "@vitejs/plugin-react": "^4.0.0",
    "@types/react": "^18.0.0"
  }
}
```

---

## 🚀 أوامر Setup المشروع

### 1. تجهيز البيئة
```bash
# Install Node.js 20 LTS
nvm install 20
nvm use 20

# Install Java 21
sudo apt install openjdk-21-jdk
java -version

# Install Maven
sudo apt install maven

# Install PostgreSQL 16
sudo apt install postgresql-16
sudo systemctl start postgresql

# Install Redis
sudo apt install redis-server
sudo systemctl start redis
```

### 2. إنشاء Frontend
```bash
npx create-next-app@latest frontend \
  --typescript \
  --tailwind \
  --eslint \
  --app \
  --src-dir \
  --import-alias "@/*"

cd frontend
npm install zustand @tanstack/react-query axios \
  react-hook-form zod @hookform/resolvers \
  next-i18next lucide-react swiper next-seo sharp
```

### 3. إنشاء Backend
```bash
# من Spring Initializr أو CLI
curl https://start.spring.io/starter.zip \
  -d type=maven-project \
  -d language=java \
  -d bootVersion=3.2.0 \
  -d groupId=com.ecommerce \
  -d artifactId=backend \
  -d javaVersion=21 \
  -d dependencies=web,data-jpa,security,validation,data-redis,postgresql,flyway,lombok \
  -o backend.zip

unzip backend.zip -d backend
cd backend
```

### 4. إنشاء Dashboard
```bash
npm create vite@latest dashboard -- --template react-ts
cd dashboard
npm install antd @ant-design/icons recharts \
  @tanstack/react-query axios react-router-dom \
  dayjs zustand
```

### 5. Database Setup
```bash
sudo -u postgres psql
CREATE DATABASE ecommerce_db;
CREATE USER ecommerce_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE ecommerce_db TO ecommerce_user;
\q
```

### 6. Environment Variables

**frontend/.env.local**
```env
NEXT_PUBLIC_API_URL=http://localhost:8080/api/v1
NEXT_PUBLIC_PAYMOB_PUBLIC_KEY=your_key
```

**backend/application-dev.yml**
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ecommerce_db
    username: ecommerce_user
    password: your_password
  redis:
    host: localhost
    port: 6379
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: true

jwt:
  secret: your_jwt_secret_key_min_32_chars
  expiration: 86400000

paymob:
  api-key: your_paymob_api_key
  integration-id: your_integration_id
```

---

## 📋 التاسكات والبرومبتات (مرتبة حسب الأولوية)

---

### 🔵 PHASE 1: Backend Foundation

---

#### TASK-BE-01: Database Schema & Migrations
**الوصف:** إنشاء كل جداول قاعدة البيانات

**Prompt لـ Claude CLI:**
```
You are working on an Egyptian e-commerce platform backend built with Spring Boot 3 and Java 21.

TASK: Create Flyway database migration files for the complete e-commerce schema.

Create these files in: src/main/resources/db/migration/

Files to create:
1. V1__create_users_table.sql
2. V2__create_categories_table.sql  
3. V3__create_products_table.sql
4. V4__create_product_images_table.sql
5. V5__create_orders_table.sql
6. V6__create_order_items_table.sql
7. V7__create_addresses_table.sql

SCHEMA REQUIREMENTS:
- users: id(UUID), name, email(unique), password, phone, role(ENUM: CUSTOMER,ADMIN), is_active, created_at, updated_at
- categories: id(UUID), name_ar, name_en, slug(unique), parent_id(self-ref), image_url, is_active, display_order
- products: id(UUID), name_ar, name_en, slug(unique), description_ar, description_en, price(DECIMAL 10,2), sale_price(DECIMAL 10,2 nullable), stock_quantity, sku(unique), category_id(FK), is_active, is_featured, meta_title, meta_description, created_at, updated_at
- product_images: id(UUID), product_id(FK), image_url, is_primary, display_order
- orders: id(UUID), order_number(unique), user_id(FK), status(ENUM), total_amount, payment_status(ENUM), payment_method, paymob_order_id, shipping_address_id(FK), notes, created_at, updated_at
- order_items: id(UUID), order_id(FK), product_id(FK), quantity, unit_price, total_price
- addresses: id(UUID), user_id(FK), full_name, phone, governorate, city, street, is_default

Use PostgreSQL syntax. Add appropriate indexes for: slugs, foreign keys, email, sku.
Add created_at and updated_at triggers for auto-update.
```

---

#### TASK-BE-02: Product Module (Entity + Repository + Service + Controller)
**الوصف:** الموديول الكامل للمنتجات

**Prompt لـ Claude CLI:**
```
You are working on an Egyptian e-commerce platform.
Stack: Spring Boot 3.2, Java 21, Spring Data JPA, PostgreSQL, Lombok, MapStruct.
Previous task (TASK-BE-01) created the database schema.

TASK: Build the complete Product module.

Create these files:
1. src/main/java/com/ecommerce/modules/product/entity/Product.java (JPA Entity)
2. src/main/java/com/ecommerce/modules/product/entity/ProductImage.java (JPA Entity)
3. src/main/java/com/ecommerce/modules/product/repository/ProductRepository.java
4. src/main/java/com/ecommerce/modules/product/dto/ProductDTO.java
5. src/main/java/com/ecommerce/modules/product/dto/ProductCreateRequest.java
6. src/main/java/com/ecommerce/modules/product/dto/ProductUpdateRequest.java
7. src/main/java/com/ecommerce/modules/product/mapper/ProductMapper.java (MapStruct)
8. src/main/java/com/ecommerce/modules/product/service/ProductService.java
9. src/main/java/com/ecommerce/modules/product/controller/ProductController.java

REQUIREMENTS:
- ProductController endpoints:
  GET /api/v1/products?page=0&size=20&category=slug&search=keyword&sort=price_asc
  GET /api/v1/products/{slug}
  POST /api/v1/admin/products (ADMIN only)
  PUT /api/v1/admin/products/{id} (ADMIN only)
  DELETE /api/v1/admin/products/{id} (ADMIN only)
  GET /api/v1/products/featured (for homepage)

- ProductService must include:
  - Redis caching with @Cacheable on GET methods (TTL 10 min)
  - @CacheEvict on create/update/delete
  - Slug auto-generation from Arabic product name (use Slugify)
  - Stock validation before any order
  - Pagination using Spring Data Page<T>

- ProductRepository:
  - findBySlug(String slug)
  - findByCategorySlugWithPagination(String categorySlug, Pageable pageable)
  - searchByNameArOrNameEn(String query, Pageable pageable)
  - findFeaturedProducts()

- Use standard ApiResponse wrapper: { success, data, message, errors }
- All validations with @Valid and custom error messages in Arabic
```

---

#### TASK-BE-03: Auth Module (Register + Login + JWT)
**الوصف:** نظام المصادقة الكامل

**Prompt لـ Claude CLI:**
```
You are working on an Egyptian e-commerce platform.
Stack: Spring Boot 3.2, Java 21, Spring Security 6, JWT (jjwt 0.12.x), Redis.
Database schema is already created (users table exists with role ENUM: CUSTOMER, ADMIN).

TASK: Build complete Authentication module.

Create these files:
1. src/main/java/com/ecommerce/modules/auth/entity/User.java (JPA Entity + UserDetails)
2. src/main/java/com/ecommerce/modules/auth/repository/UserRepository.java
3. src/main/java/com/ecommerce/modules/auth/dto/RegisterRequest.java
4. src/main/java/com/ecommerce/modules/auth/dto/LoginRequest.java
5. src/main/java/com/ecommerce/modules/auth/dto/AuthResponse.java
6. src/main/java/com/ecommerce/modules/auth/service/JwtService.java
7. src/main/java/com/ecommerce/modules/auth/service/AuthService.java
8. src/main/java/com/ecommerce/modules/auth/controller/AuthController.java
9. src/main/java/com/ecommerce/config/SecurityConfig.java
10. src/main/java/com/ecommerce/config/JwtAuthFilter.java

REQUIREMENTS:
- Endpoints:
  POST /api/v1/auth/register → returns JWT token
  POST /api/v1/auth/login → returns JWT token
  POST /api/v1/auth/refresh → refresh token
  POST /api/v1/auth/logout → invalidate token in Redis
  GET /api/v1/auth/me → get current user profile

- JWT Strategy:
  - Access token TTL: 24h
  - Refresh token TTL: 7 days stored in Redis
  - On logout: add access token to Redis blacklist
  - JwtAuthFilter checks blacklist on every request

- Security Rules:
  - Public: GET /api/v1/products/**, GET /api/v1/categories/**, POST /api/v1/auth/**
  - CUSTOMER: /api/v1/orders/**, /api/v1/cart/**, /api/v1/user/**
  - ADMIN: /api/v1/admin/**

- Validation:
  - Email format validation
  - Password: min 8 chars, at least 1 number
  - Phone: Egyptian format (01x-xxxx-xxxx)
  - Error messages in Arabic

- BCrypt password encoding
- CORS configured for frontend (localhost:3000) and dashboard (localhost:5173)
```

---

#### TASK-BE-04: Order Module + Payment (Paymob Integration)
**الوصف:** نظام الطلبات وبوابة الدفع Paymob

**Prompt لـ Claude CLI:**
```
You are working on an Egyptian e-commerce platform.
Stack: Spring Boot 3.2, Java 21, Spring WebFlux (for HTTP calls), PostgreSQL.
Auth module is complete (TASK-BE-03). Products module is complete (TASK-BE-02).

TASK: Build Order module with Paymob payment gateway integration.

Create these files:
1. src/main/java/com/ecommerce/modules/order/entity/Order.java
2. src/main/java/com/ecommerce/modules/order/entity/OrderItem.java
3. src/main/java/com/ecommerce/modules/order/dto/CreateOrderRequest.java
4. src/main/java/com/ecommerce/modules/order/dto/OrderDTO.java
5. src/main/java/com/ecommerce/modules/order/service/OrderService.java
6. src/main/java/com/ecommerce/modules/order/controller/OrderController.java
7. src/main/java/com/ecommerce/modules/payment/PaymobService.java
8. src/main/java/com/ecommerce/modules/payment/PaymentController.java
9. src/main/java/com/ecommerce/modules/payment/dto/PaymobWebhookDTO.java

ORDER ENDPOINTS:
  POST /api/v1/orders → create order (CUSTOMER)
  GET /api/v1/orders → get my orders (CUSTOMER)
  GET /api/v1/orders/{id} → get order details
  GET /api/v1/admin/orders → all orders with filters (ADMIN)
  PATCH /api/v1/admin/orders/{id}/status → update order status (ADMIN)

PAYMOB INTEGRATION FLOW:
Step 1: POST to https://accept.paymob.com/api/auth/tokens (get auth token using api_key)
Step 2: POST to https://accept.paymob.com/api/ecommerce/orders (create Paymob order)
Step 3: POST to https://accept.paymob.com/api/acceptance/payment_keys (get payment key)
Step 4: Return iFrame URL to frontend: https://accept.paymob.com/api/acceptance/iframes/{iframe_id}?payment_token={payment_key}
Step 5: Handle webhook at POST /api/v1/payment/webhook
  - Verify HMAC signature for security
  - Update order payment_status based on success/failure
  - Reduce product stock on success

PAYMENT ENDPOINTS:
  POST /api/v1/payment/initiate/{orderId} → returns Paymob iFrame URL
  POST /api/v1/payment/webhook → Paymob callback (public, verify HMAC)

ORDER STATUS FLOW: PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED / CANCELLED

Use @Transactional on order creation.
Lock product stock rows with pessimistic locking to prevent overselling.
Store paymob_order_id and payment_key in order record.
Read Paymob config from application.yml (api_key, integration_id, iframe_id, hmac_secret).
```

---

### 🟢 PHASE 2: Frontend (Next.js)

---

#### TASK-FE-01: Project Setup + RTL + i18n
**الوصف:** تجهيز المشروع مع دعم العربية

**Prompt لـ Claude CLI:**
```
You are setting up a Next.js 15 e-commerce frontend for an Egyptian market.
Stack: Next.js 15 App Router, TypeScript, Tailwind CSS, next-i18next.

TASK: Configure the project for Arabic RTL support and i18n.

Files to create/modify:
1. next.config.ts → configure i18n (ar default, en supported), image domains
2. app/layout.tsx → set dir="rtl", lang="ar", Arabic Google Fonts (Cairo)
3. tailwind.config.ts → RTL plugin, custom colors for the brand
4. public/locales/ar/common.json → Arabic translations
5. public/locales/en/common.json → English translations
6. lib/i18n.ts → i18n configuration
7. components/layout/Header.tsx → responsive Arabic navbar with cart icon
8. components/layout/Footer.tsx → Arabic footer with links
9. app/globals.css → RTL utilities, custom scrollbar

REQUIREMENTS:
- Default language: Arabic (RTL layout)
- Font: Cairo (Arabic Google Font) for all text
- Brand colors: primary #1a1a2e, accent #e94560, success #0f9b58 (Egyptian green)
- Header: Logo, navigation links in Arabic, search bar, cart icon with count badge
- All Tailwind margins/paddings should work in RTL (use ms-/me- instead of ml-/mr-)
- Add JSON translations for: nav items, buttons, cart labels, checkout labels
- Tailwind RTL: use @tailwindcss/rtl plugin
- Meta tags: Arabic locale, Egypt targeting
```

---

#### TASK-FE-02: Product Listing Page (SEO-Optimized)
**الوصف:** صفحة المنتجات مع SSG/ISR

**Prompt لـ Claude CLI:**
```
You are building the product listing page for an Egyptian e-commerce Next.js 15 app.
Stack: Next.js 15 App Router, TypeScript, Tailwind CSS RTL, React Query, Zustand.
Backend API is at: process.env.NEXT_PUBLIC_API_URL
Previous task (TASK-FE-01) set up layout, RTL, and i18n.

TASK: Build SEO-optimized product listing with category filtering.

Files to create:
1. app/(store)/products/page.tsx → main listing page (Server Component with ISR)
2. app/(store)/categories/[slug]/page.tsx → category page (generateStaticParams)
3. components/product/ProductCard.tsx → product card component
4. components/product/ProductGrid.tsx → grid layout
5. components/product/ProductFilters.tsx → filters sidebar (price, category)
6. components/product/SortSelect.tsx → sort dropdown
7. lib/api/products.ts → API fetching functions
8. types/product.ts → TypeScript interfaces

REQUIREMENTS:
- ProductCard: image (next/image optimized), name in Arabic, price in EGP, add to cart button
- Use generateMetadata() for dynamic SEO meta tags per category
- Category pages: generateStaticParams() for static generation
- Revalidate ISR every 300 seconds (5 min) for price/stock updates
- Pagination: infinite scroll using Intersection Observer
- URL params: ?page=1&sort=price_asc&category=electronics
- Loading skeleton using Tailwind animate-pulse
- Empty state with Arabic message
- Price display: format as "٢٥٠ ج.م" (Arabic numerals + Egyptian Pound)
- ProductCard hover effect: slight scale + shadow
- Add to cart: optimistic update in Zustand cart store
```

---

#### TASK-FE-03: Product Detail Page (SSG + SEO)
**الوصف:** صفحة تفاصيل المنتج

**Prompt لـ Claude CLI:**
```
You are building the product detail page for an Egyptian e-commerce Next.js 15 app.
Stack: Next.js 15 App Router, TypeScript, Tailwind CSS RTL.
Product listing (TASK-FE-02) is complete. API types are defined in types/product.ts.

TASK: Build SEO-optimized product detail page.

Files to create:
1. app/(store)/products/[slug]/page.tsx → static product page (generateStaticParams)
2. components/product/ProductImages.tsx → image gallery with thumbnails
3. components/product/ProductInfo.tsx → price, stock, add to cart
4. components/product/ProductDescription.tsx → tabbed description
5. components/product/RelatedProducts.tsx → related products carousel

REQUIREMENTS:
- generateStaticParams(): fetch all product slugs at build time
- generateMetadata(): use product name_ar for title, meta_description for description
- JSON-LD structured data (Product schema) for Google rich snippets
- ProductImages: main image + thumbnails, zoom on hover (no library, CSS only)
- ProductInfo: 
  - Price with sale price (show old price crossed out)
  - Stock badge: "متوفر" (green) / "غير متوفر" (red) / "آخر 5 قطع" (orange)
  - Quantity selector (+ / - buttons)
  - Add to cart button with loading state
  - Favorite/wishlist toggle
- Breadcrumb navigation: الرئيسية / الفئة / المنتج
- Open Graph tags for social sharing
- RelatedProducts: horizontal scroll carousel, same category
- revalidate: 60 seconds
```

---

#### TASK-FE-04: Cart + Checkout Flow
**الوصف:** سلة التسوق وصفحة الدفع

**Prompt لـ Claude CLI:**
```
You are building the cart and checkout for an Egyptian e-commerce Next.js 15 app.
Stack: Next.js 15, TypeScript, Tailwind RTL, Zustand, React Hook Form, Zod.
Product pages (TASK-FE-02, TASK-FE-03) are complete.
Backend endpoints: POST /api/v1/orders, POST /api/v1/payment/initiate/{orderId}

TASK: Build cart and checkout pages.

Files to create:
1. store/cartStore.ts → Zustand cart store (persist to localStorage)
2. app/(store)/cart/page.tsx → cart page
3. app/(store)/checkout/page.tsx → checkout page
4. components/cart/CartItem.tsx → single cart item
5. components/cart/CartSummary.tsx → order summary sidebar
6. components/checkout/ShippingForm.tsx → address form
7. components/checkout/PaymentStep.tsx → Paymob iFrame integration
8. lib/api/orders.ts → order API calls

CART STORE REQUIREMENTS:
- items: CartItem[] (product_id, name_ar, image, price, quantity, max_stock)
- actions: addItem, removeItem, updateQuantity, clearCart
- computed: totalItems, totalPrice
- Persist to localStorage with zustand/middleware persist

CHECKOUT FLOW:
Step 1: Shipping form (name, phone, governorate dropdown, city, street)
  - Egyptian governorates list in Arabic (القاهرة، الجيزة، الإسكندرية...)
  - Validate Egyptian phone: /^(010|011|012|015)[0-9]{8}$/
Step 2: Order summary review
Step 3: Call POST /api/v1/orders → get orderId
Step 4: Call POST /api/v1/payment/initiate/{orderId} → get iFrame URL
Step 5: Show Paymob iFrame in modal/redirect
Step 6: Success page after payment

- React Hook Form + Zod for validation
- Error messages in Arabic
- Show loading spinner during API calls
- Handle payment failure with Arabic error message
```

---

### 🟣 PHASE 3: Admin Dashboard

---

#### TASK-DASH-01: Dashboard Setup + Layout + Auth
**الوصف:** تجهيز الداشبورد مع نظام الدخول

**Prompt لـ Claude CLI:**
```
You are building an admin dashboard for an Egyptian e-commerce platform.
Stack: React 18, Vite 5, TypeScript, Ant Design 5, React Router 6, React Query, Zustand.
Backend Auth API: POST /api/v1/auth/login (returns JWT for ADMIN role users).

TASK: Setup admin dashboard with authentication and main layout.

Files to create:
1. src/main/main.tsx → app entry with providers
2. src/router/index.tsx → React Router config with protected routes
3. src/store/authStore.ts → Zustand auth store (JWT, user info)
4. src/pages/Login.tsx → login page
5. src/components/layout/AppLayout.tsx → sidebar + header layout
6. src/components/layout/Sidebar.tsx → navigation menu
7. src/lib/axiosInstance.ts → Axios with JWT interceptor + refresh

REQUIREMENTS:
- Login page: Ant Design Form, email + password, Arabic labels
- JWT stored in localStorage via Zustand persist
- Axios interceptor: add Bearer token to all requests
- Auto-redirect to /login if 401 response
- Sidebar menu items (Arabic): 
  لوحة التحكم (Dashboard), المنتجات (Products), الطلبات (Orders), الفئات (Categories), التقارير (Analytics)
- Ant Design ConfigProvider with Arabic locale (ar_EG)
- Protected Route component: redirect to /login if not authenticated
- Main Layout: collapsible sidebar, top header with user name + logout
```

---

#### TASK-DASH-02: Products Management (CRUD)
**الوصف:** إدارة المنتجات في الداشبورد

**Prompt لـ Claude CLI:**
```
You are building the products management section of an Egyptian e-commerce admin dashboard.
Stack: React 18, TypeScript, Ant Design 5, React Query, Axios.
Dashboard layout is complete (TASK-DASH-01). 
Backend endpoints: GET/POST/PUT/DELETE /api/v1/admin/products

TASK: Build complete product management CRUD.

Files to create:
1. src/pages/Products/ProductsList.tsx → table with all products
2. src/pages/Products/ProductForm.tsx → create/edit form modal
3. src/services/products.service.ts → API calls

REQUIREMENTS:
- ProductsList:
  Ant Design Table with columns: صورة, الاسم, الفئة, السعر, المخزون, الحالة, الإجراءات
  Search by name (debounced 300ms)
  Filter by category (Select dropdown)
  Sort by price, stock
  Pagination (server-side, 20 per page)
  Row actions: تعديل (edit), حذف (delete with confirm modal), تفعيل/إيقاف toggle
  Bulk actions: delete selected, activate selected

- ProductForm (Modal):
  Fields: اسم المنتج (AR), اسم المنتج (EN), الفئة (select), السعر, سعر البيع (optional), 
  المخزون, SKU, الوصف (AR) (rich text), صور المنتج (upload multiple)
  Image upload: preview + reorder + delete
  Arabic/English tabs for bilingual content
  Zod validation with Arabic error messages
  Submit: POST or PUT based on mode
  Optimistic update via React Query mutation + cache invalidation

- Use React Query for all API calls
- Show success/error Arabic toast notifications via Ant Design message
```

---

#### TASK-DASH-03: Orders Management + Analytics
**الوصف:** إدارة الطلبات ولوحة الإحصائيات

**Prompt لـ Claude CLI:**
```
You are building orders management and analytics for an Egyptian e-commerce admin dashboard.
Stack: React 18, TypeScript, Ant Design 5, Recharts, React Query.
Products management is complete (TASK-DASH-02).
Backend endpoints: 
  GET /api/v1/admin/orders?status=&date_from=&date_to=&page=
  PATCH /api/v1/admin/orders/{id}/status
  GET /api/v1/admin/analytics/summary → { totalSales, totalOrders, newCustomers, avgOrderValue }
  GET /api/v1/admin/analytics/sales-chart → [{ date, revenue, orders }] last 30 days

TASK: Build orders management and analytics dashboard.

Files to create:
1. src/pages/Orders/OrdersList.tsx → orders table
2. src/pages/Orders/OrderDetail.tsx → order detail drawer
3. src/pages/Dashboard.tsx → analytics overview
4. src/components/charts/SalesChart.tsx → Recharts line chart
5. src/components/charts/TopProducts.tsx → bar chart top selling
6. src/services/orders.service.ts
7. src/services/analytics.service.ts

ORDERS REQUIREMENTS:
- Table columns: رقم الطلب, العميل, المبلغ, الحالة, طريقة الدفع, التاريخ, الإجراءات
- Status color badges: PENDING(orange), CONFIRMED(blue), SHIPPED(purple), DELIVERED(green), CANCELLED(red)
- Filter by status, date range (Ant Design DatePicker), search by order number
- OrderDetail drawer: customer info, items list, address, status update dropdown
- Status update: PATCH request + React Query invalidation

ANALYTICS REQUIREMENTS:
- Dashboard page stats cards: إجمالي المبيعات, عدد الطلبات, عملاء جدد, متوسط الطلب
- SalesChart: Recharts LineChart, last 30 days, responsive, Arabic labels
- TopProducts: BarChart, top 5 products by revenue
- All numbers formatted in Arabic with EGP currency
- Date range filter affects all charts
- Auto-refresh every 5 minutes using React Query refetchInterval
```

---

## 🔐 Security Checklist
- [ ] HTTPS في Production
- [ ] JWT secrets في Environment Variables
- [ ] Paymob HMAC verification في كل Webhook
- [ ] SQL Injection prevention عبر JPA
- [ ] XSS prevention عبر React/Next.js
- [ ] CORS configured لـ domains المحددة فقط
- [ ] Rate limiting على Auth endpoints
- [ ] Pessimistic locking على stock updates
- [ ] Input validation على Frontend وBackend

## 📊 SEO Checklist (Next.js)
- [ ] generateMetadata() على كل page
- [ ] JSON-LD structured data على Product pages
- [ ] Open Graph tags
- [ ] Sitemap.xml auto-generated
- [ ] robots.txt
- [ ] Arabic hreflang tags
- [ ] Core Web Vitals optimization (LCP, CLS, FID)
- [ ] Image optimization عبر next/image
- [ ] URL structure: /products/[slug-arabic]

## 🧪 Testing Strategy
- Backend: JUnit 5 + Mockito للـ Services
- Frontend: Jest + React Testing Library
- E2E: Playwright للـ checkout flow
- Load Testing: Apache JMeter (target: 1000 concurrent users)
