# BadmintonShop Backend (Node.js + Express + Prisma + SQLite)

## Chạy nhanh
```bash
cd backend
npm run setup   # cài package, tạo DB SQLite và nạp dữ liệu mẫu
npm run dev     # chạy server ở cổng 3000 (auto-reload)
```

Mở trang **Web Admin** trên trình duyệt:
- `http://localhost:3000/admin` (đăng nhập `admin@badmintonshop.com` / `admin123`)

Kiểm tra API:
```bash
npm run test:api
```

## Tài khoản mẫu (sau khi seed)
- **Admin:** `admin@badmintonshop.com` / `admin123`
- **Khách hàng:** `an.nguyen@gmail.com` / `123456`

## Kết nối từ Android App
- Máy ảo Android Emulator: mặc định trỏ tới `http://10.0.2.2:3000/` trong `ApiClient.kt`.
- Điện thoại thật (cùng Wi-Fi): sửa `BASE_URL` trong `ApiClient.kt` thành IP LAN của máy tính (xem log khi chạy `npm run dev`), và thêm IP đó vào `app/src/main/res/xml/network_security_config.xml`.

## Các bảng CSDL (`prisma/schema.prisma`)
1. `users` — tài khoản khách hàng & admin (`role`: `CUSTOMER` | `ADMIN`, mật khẩu băm `bcrypt`).
2. `products` — danh mục sản phẩm (`isActive` hỗ trợ xóa mềm để không mất lịch sử đơn hàng).
3. `product_specs` — thông số kỹ thuật 1-1 với `products` (trọng lượng, điểm cân bằng, độ dẻo, mức căng, cỡ giày, đường kính cước).
4. `orders` & `order_items` — đơn hàng và chi tiết từng dòng hàng (lưu snapshot giá tại thời điểm đặt; đặt đơn tự trừ kho nguyên tử, hủy đơn tự hoàn kho).
5. `favorites` — danh sách sản phẩm yêu thích (`users` N-N `products`).
6. `notifications` — thông báo tự động tạo khi đăng ký, đặt đơn, hủy đơn, hoặc admin đổi trạng thái đơn.
7. `reviews` — đánh giá sản phẩm, tự tính lại `rating` & `reviewCount`.

## Các endpoint chính
- `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `GET /api/v1/auth/me`
- `GET /api/v1/products`, `POST /api/v1/products` (Admin), `PUT /api/v1/products/:id` (Admin), `DELETE /api/v1/products/:id` (Admin)
- `GET /api/v1/orders`, `POST /api/v1/orders`, `POST /api/v1/orders/:id/cancel`, `PUT /api/v1/orders/:id/status` (Admin)
- `GET /api/v1/wishlist`, `POST /api/v1/wishlist/:productId/toggle`
- `GET /api/v1/notifications`, `PUT /api/v1/notifications/read-all`, `PUT /api/v1/notifications/:id/read`, `DELETE /api/v1/notifications/read`, `DELETE /api/v1/notifications/:id`
- `GET /api/v1/sync/state` — trả về version hash nhẹ để app đồng bộ tự động giữa Admin và Khách hàng.
- `GET /api/v1/admin/stats`, `GET /api/v1/admin/users` (Admin)
