# 🏸 BadmintonShop — Ứng Dụng Bán Đồ Cầu Lông & Hệ Thống Quản Trị Web

**BadmintonShop** là hệ thống thương mại điện tử chuyên về vợt, giày, cước đan vợt và phụ kiện cầu lông, gồm 3 thành phần đồng bộ hoàn toàn qua chung một cơ sở dữ liệu:
1. **App Android (Khách hàng):** viết bằng Kotlin + Jetpack Compose.
2. **Backend REST API:** viết bằng Node.js + Express + Prisma ORM + SQLite.
3. **Web Admin Portal:** giao diện quản trị chạy trên trình duyệt tại `http://localhost:3000/admin`.

---

## 1. Công nghệ sử dụng

| Thành phần | Công nghệ |
|---|---|
| **Android Client** | Kotlin, Jetpack Compose, Material 3, Navigation Compose, Retrofit2, OkHttp, Gson, Coil |
| **Backend API** | Node.js (>= 18), Express 4, Prisma ORM 6, SQLite, JWT (`jsonwebtoken`), `bcryptjs`, `zod`, `multer` |
| **Web Admin** | HTML5, CSS3, Vanilla JS (SPA tích hợp sẵn trong Express, không cần build tool) |

---

## 2. Cấu trúc thư mục

```text
BadmintonShop/
├── app/                          # Mã nguồn Android App (Khách hàng)
│   └── src/main/java/com/example/badmintonshop/
│       ├── data/
│       │   ├── api/              # ApiClient (Retrofit + JWT), BadmintonApiService
│       │   ├── model/            # Product, Order, CartItem, Review, User, ...
│       │   └── repository/       # Auth, Product, Order, Cart, Wishlist, Notification
│       ├── ui/customer/          # Các màn hình: Home, Catalog, Detail, Cart, Checkout, Orders, AI Gear...
│       └── MainActivity.kt       # Điều hướng + đồng bộ nền realtime
├── backend/                      # Server REST API + Database + Web Admin
│   ├── prisma/
│   │   ├── schema.prisma         # Định nghĩa 8 bảng CSDL
│   │   ├── seed.js               # Nạp dữ liệu mẫu (Admin, Khách, Sản phẩm, Đơn hàng, Đánh giá)
│   │   ├── dev.db                # File SQLite Database
│   │   └── badmintonshop.sql     # File SQL dump (Schema + Data)
│   ├── public/admin/             # Trang Web Admin Portal (/admin)
│   ├── src/
│   │   ├── routes/               # auth, products, orders, user-data, misc (reviews/sync/admin), uploads
│   │   ├── middleware/           # JWT auth, requireAdmin, validation, error handler
│   │   └── utils/serializers.js  # Chuẩn hóa JSON khớp 100% Kotlin data class
│   ├── scripts/
│   │   ├── smoke-test.js         # Kiểm thử tự động toàn bộ API
│   │   └── export-sql.js         # Xuất database ra file .sql
│   └── uploads/                  # Thư mục lưu ảnh sản phẩm được Admin upload
└── README.md
```

---

## 3. Yêu cầu môi trường

- **Node.js** phiên bản `18` trở lên (khuyên dùng Node 20/24).
- **Android Studio** (bản hỗ trợ AGP 9 / JDK đi kèm Android Studio).
- **Android Emulator** (API 24 trở lên) hoặc điện thoại Android thật cùng mạng Wi-Fi.

---

## 4. Hướng dẫn cài đặt và khởi chạy

### Bước 1: Cài đặt & chạy Backend (bắt buộc chạy trước khi mở App)

Mở Terminal / PowerShell tại thư mục gốc dự án:

```powershell
cd backend
npm install
```

Tạo file cấu hình `.env` từ file mẫu (nếu chưa có):

```powershell
copy .env.example .env
```

Khởi tạo cơ sở dữ liệu SQLite và nạp dữ liệu mẫu:

```powershell
npm run db:push
npm run db:seed
```

Khởi động server:

```powershell
npm run dev
```

Khi chạy thành công, terminal sẽ hiển thị:
- **Web Admin Portal:** `http://localhost:3000/admin`
- **API Health Check:** `http://localhost:3000/api/v1/health`
- **Địa chỉ cho Android Emulator:** `http://10.0.2.2:3000/`

---

### Bước 2: Sử dụng Trang Quản Trị Web Admin

1. Mở trình duyệt và truy cập: **`http://localhost:3000/admin`**
2. Đăng nhập bằng tài khoản quản trị mặc định:
   - **Email:** `admin@badmintonshop.com`
   - **Mật khẩu:** `admin123`
3. Các chức năng chính trên Web Admin:
   - **Thống kê tổng quan:** doanh thu, đơn đang chuẩn bị/đan cước, tổng sản phẩm, số khách hàng, cảnh báo sắp hết kho.
   - **Kho Sản Phẩm:** thêm/sửa/xóa sản phẩm, chọn danh mục, nhập thông số kỹ thuật (vợt/giày/cước), **upload trực tiếp file ảnh** (`.png`, `.jpg`, `.jpeg`, `.webp`, `.gif`), đánh dấu *Nổi bật* / *Bán chạy*.
   - **Quản Lý Đơn Hàng:** lọc theo trạng thái, xem chi tiết đơn (gồm dịch vụ đan cước, mức căng, size giày), cập nhật trạng thái đơn hàng (tự động gửi thông báo về app khách).
   - **Khách Hàng:** xem danh sách tài khoản đã đăng ký và số đơn hàng.

---

### Bước 3: Chạy App Android (Khách hàng)

1. Mở thư mục `BadmintonShop` bằng **Android Studio**.
2. Đợi Gradle Sync hoàn tất.
3. Chọn một **Android Emulator** và bấm **Run (▶)**.
   - App mặc định trỏ tới `http://10.0.2.2:3000/` (tự nối tới `localhost:3000` trên máy tính).
   - **Nếu chạy trên điện thoại thật (cùng Wi-Fi):**
     1. Xem địa chỉ LAN IP in ra ở terminal khi chạy `npm run dev` (VD: `http://192.168.1.10:3000/`).
     2. Cập nhật `BASE_URL` trong `app/src/main/java/com/example/badmintonshop/data/api/ApiClient.kt`.
     3. Thêm IP đó vào `app/src/main/res/xml/network_security_config.xml`.

---

## 5. Tài khoản mẫu

| Vai trò | Email | Mật khẩu | Nơi đăng nhập |
|---|---|---|---|
| **Quản trị viên (Admin)** | `admin@badmintonshop.com` | `admin123` | Trang Web Admin (`http://localhost:3000/admin`) |
| **Khách hàng (Customer)** | `an.nguyen@gmail.com` | `123456` | App Android (hoặc tự bấm *Đăng Ký* tài khoản mới) |

---

## 6. Các tính năng nổi bật của App Android

- **Trang chủ & Danh mục:** lọc theo danh mục (Vợt, Giày, Cước, Quần áo, Phụ kiện), thương hiệu và từ khóa tìm kiếm.
- **Chi tiết sản phẩm & Dịch vụ đan cước:** xem thông số kỹ thuật chi tiết, chọn cước + mức căng (Lbs/kg) cho vợt hoặc chọn size giày.
- **Đánh giá & Bình luận realtime:** người dùng chấm 1–5 sao, viết cảm nhận (kèm cước/size đã dùng), xóa đánh giá của chính mình; tự động cập nhật realtime từ DB và tính lại điểm sao trung bình.
- **Giỏ hàng & Thanh toán (COD / VietQR):** tự động trừ tồn kho nguyên tử trên server khi đặt hàng và hoàn kho khi hủy đơn đang chuẩn bị.
- **Tư vấn thông số vợt (AI Gear Match):** gợi ý vợt & mức căng phù hợp theo lối chơi, trình độ và lực cổ tay.
- **Yêu thích (Wishlist) & Thông báo:** lưu đồng bộ trên server, nhận thông báo ngay khi Admin đổi trạng thái đơn hàng.
- **Đồng bộ nền tự động:** App tự kiểm tra `/api/v1/sync/state` mỗi 5 giây nên sản phẩm mới hoặc cập nhật từ Web Admin hiển thị gần như tức thì.

---

## 7. Cơ sở dữ liệu & Các lệnh hữu ích

Hệ thống gồm **8 bảng** định nghĩa trong `backend/prisma/schema.prisma`:
`users`, `products`, `product_specs`, `orders`, `order_items`, `favorites`, `notifications`, `reviews`.

Các lệnh tiện ích chạy trong thư mục `backend/`:

```powershell
npm run dev          # Chạy backend ở chế độ phát triển (tự reload khi sửa code)
npm run test:api     # Chạy bộ smoke-test tự động kiểm tra toàn bộ API & upload ảnh
npm run db:studio    # Mở giao diện xem/sửa dữ liệu Prisma Studio trên trình duyệt
npm run db:reset     # Xóa sạch DB và nạp lại dữ liệu mẫu ban đầu
node scripts/export-sql.js   # Xuất lại toàn bộ DB ra file backend/prisma/badmintonshop.sql
```

---

## 8. Xử lý sự cố thường gặp

- **App báo không kết nối được backend (`http://10.0.2.2:3000/`):** kiểm tra terminal đã chạy `npm run dev` trong thư mục `backend/` chưa, và mở thử `http://localhost:3000/api/v1/health` trên trình duyệt.
- **Ảnh vừa upload không hiển thị trên điện thoại thật:** đảm bảo điện thoại và máy tính cùng Wi-Fi, tắt chặn cổng `3000` trên Windows Firewall, và cập nhật đúng LAN IP trong `ApiClient.kt` + `network_security_config.xml`.
- **Muốn chuyển từ SQLite sang MySQL / PostgreSQL:** đổi `provider` trong `backend/prisma/schema.prisma` và `DATABASE_URL` trong `backend/.env`, sau đó chạy `npm run db:push` và `npm run db:seed`.
