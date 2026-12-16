/* eslint-disable no-console */
// Seed data mirrors app/src/main/java/com/example/badmintonshop/data/mock/MockData.kt
require('dotenv').config({ quiet: true });
const bcrypt = require('bcryptjs');
const { PrismaClient } = require('@prisma/client');

const prisma = new PrismaClient();

const IMG = {
  racket1: 'https://images.unsplash.com/photo-1626224583764-f87db24ac4ea?w=600&auto=format&fit=crop&q=80',
  racket2: 'https://images.unsplash.com/photo-1617083934555-ac7d4fed8814?w=600&auto=format&fit=crop&q=80',
  racket3: 'https://images.unsplash.com/photo-1521537634581-0dced2efa2a3?w=600&auto=format&fit=crop&q=80',
  racket4: 'https://images.unsplash.com/photo-1554068865-24cecd4e34b8?w=600&auto=format&fit=crop&q=80',
  string: 'https://images.unsplash.com/photo-1544717305-2782549b5136?w=600&auto=format&fit=crop&q=80',
  shoes: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=600&auto=format&fit=crop&q=80',
  bag: 'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=600&auto=format&fit=crop&q=80',
};

const products = [
  { id: 'p1', name: 'Yonex Astrox 100ZZ Kurenai', brand: 'Yonex', price: 4550000, originalPrice: 4900000, imageUrl: IMG.racket1, category: 'RACKET', spec: { weight: 'U4', balance: 'HEAD_HEAVY', flex: 'STIFF', maxTensionLbs: 28 }, stockQuantity: 12, rating: 4.9, reviewCount: 128, description: 'Dòng vợt cao cấp nhất của Yonex, chuyên dành cho lối chơi tấn công vũ bão với thân vợt siêu cứng và đầu nặng.', isBestSeller: true, isFeatured: true },
  { id: 'p2', name: 'Yonex Astrox 88D Pro Gen 3', brand: 'Yonex', price: 4390000, originalPrice: 4700000, imageUrl: IMG.racket2, category: 'RACKET', spec: { weight: 'U4', balance: 'HEAD_HEAVY', flex: 'STIFF', maxTensionLbs: 29 }, stockQuantity: 8, rating: 4.8, reviewCount: 95, description: 'Vợt tấn công cầu sau hoàn hảo cho đánh đôi, trợ lực đập cắm và uy lực cực đại.', isBestSeller: true, isFeatured: true },
  { id: 'p3', name: 'Li-Ning Halbertec 9000', brand: 'Li-Ning', price: 4600000, originalPrice: 5100000, imageUrl: IMG.racket3, category: 'RACKET', spec: { weight: 'U4', balance: 'EVEN_BALANCE', flex: 'MEDIUM', maxTensionLbs: 30 }, stockQuantity: 15, rating: 4.9, reviewCount: 74, description: 'Dòng vợt kiểm soát điều cầu đỉnh cao của Li-Ning, thân dẻo vừa phải giúp điều tiết nhịp độ trận đấu linh hoạt.', isBestSeller: false, isFeatured: true },
  { id: 'p4', name: 'Victor Thruster Ryuga II Pro', brand: 'Victor', price: 4200000, originalPrice: 4500000, imageUrl: IMG.racket4, category: 'RACKET', spec: { weight: 'U3', balance: 'HEAD_HEAVY', flex: 'STIFF', maxTensionLbs: 31 }, stockQuantity: 5, rating: 4.7, reviewCount: 62, description: 'Vợt rồng Ryuga II với thiết kế ma mị, uy lực đập smash bộc phát thích hợp cho vận động viên lực tay khỏe.', isBestSeller: true, isFeatured: false },
  { id: 'p5', name: 'Yonex Nanoflare 800 Pro', brand: 'Yonex', price: 4350000, originalPrice: 4650000, imageUrl: IMG.racket1, category: 'RACKET', spec: { weight: 'U4', balance: 'HEAD_LIGHT', flex: 'STIFF', maxTensionLbs: 28 }, stockQuantity: 20, rating: 4.8, reviewCount: 88, description: 'Ông vua của tốc độ và phản tạt, giúp bạn phản ứng nhanh nhạy trong các pha vung vợt chớp nhoáng.', isBestSeller: false, isFeatured: true },
  { id: 'p6', name: 'Cước Yonex BG65 Titanium', brand: 'Yonex', price: 140000, originalPrice: 160000, imageUrl: IMG.string, category: 'STRING', spec: { stringGauge: '0.70mm' }, stockQuantity: 150, rating: 5.0, reviewCount: 310, description: 'Loại cước quốc dân độ bền cao nhất của Yonex, tiếng nổ vang và phủ Titanium gia tăng lực nảy.', isBestSeller: true, isFeatured: false },
  { id: 'p7', name: 'Cước Yonex Exbolt 65', brand: 'Yonex', price: 190000, originalPrice: 210000, imageUrl: IMG.string, category: 'STRING', spec: { stringGauge: '0.65mm' }, stockQuantity: 80, rating: 4.9, reviewCount: 205, description: 'Cước trợ lực siêu việt, tạo ra âm thanh smash nổ đanh giòn tan vang khắp nhà thi đấu.', isBestSeller: true, isFeatured: true },
  { id: 'p8', name: 'Giày Yonex Power Cushion 65Z3 Trắng', brand: 'Yonex', price: 2950000, originalPrice: 3200000, imageUrl: IMG.shoes, category: 'SHOES', spec: { shoeSizes: '39,40,41,42,43' }, stockQuantity: 18, rating: 4.9, reviewCount: 112, description: 'Đôi giày huyền thoại được các VĐV thế giới tin dùng, công nghệ Power Cushion+ giảm chấn cực hiệu quả.', isBestSeller: true, isFeatured: true },
  { id: 'p9', name: 'Bao Vợt Yonex Pro 6 Ngăn 2026', brand: 'Yonex', price: 1250000, originalPrice: 1400000, imageUrl: IMG.bag, category: 'ACCESSORY', spec: null, stockQuantity: 25, rating: 4.8, reviewCount: 45, description: 'Túi đựng vợt cao cấp chống nhiệt tốt, ngăn chứa giày riêng biệt rộng rãi.', isBestSeller: false, isFeatured: false },
];

async function main() {
  console.log('🌱 Seeding database...');

  // Users
  const admin = await prisma.user.upsert({
    where: { email: 'admin@badmintonshop.com' },
    update: {},
    create: { name: 'Chủ Shop (Admin)', email: 'admin@badmintonshop.com', passwordHash: await bcrypt.hash('admin123', 10), role: 'ADMIN' },
  });
  const customer = await prisma.user.upsert({
    where: { email: 'an.nguyen@gmail.com' },
    update: {},
    create: {
      name: 'Nguyễn Văn An', email: 'an.nguyen@gmail.com', passwordHash: await bcrypt.hash('123456', 10),
      role: 'CUSTOMER', phone: '0908123456', address: '123 Nguyễn Trãi, Phường 2, Quận 5, TP.HCM',
    },
  });

  // Products (+ specs). createdAt staggered so p1 is newest-first like the mock list order.
  const now = Date.now();
  for (const [index, p] of products.entries()) {
    const { spec, ...data } = p;
    const createdAt = new Date(now - (index + 1) * 60_000);
    // eslint-disable-next-line no-await-in-loop
    await prisma.product.upsert({
      where: { id: p.id },
      update: {},
      create: { ...data, createdAt, ...(spec ? { spec: { create: spec } } : {}) },
    });
  }

  // Sample orders
  const p1 = products[0]; const p7 = products[6]; const p8 = products[7];
  await prisma.order.upsert({
    where: { id: 'ORD-8821' },
    update: {},
    create: {
      id: 'ORD-8821', userId: customer.id, customerName: 'Trần Minh Khoa', customerPhone: '0908123456',
      customerAddress: '123 Nguyễn Thị Minh Khai, Q1, TP.HCM', totalAmount: p1.price + p7.price, status: 'PREPARING',
      note: 'Đan cước Yonex Exbolt 65 mức 11kg (24 lbs), lấy gấp trong ngày', createdAt: new Date('2026-03-01T03:30:00Z'),
      items: { create: [{ productId: p1.id, productName: p1.name, unitPrice: p1.price, quantity: 1, stringProductId: p7.id, stringName: p7.name, stringPrice: p7.price, stringTensionLbs: 24, lineTotal: p1.price + p7.price }] },
    },
  });
  await prisma.order.upsert({
    where: { id: 'ORD-8820' },
    update: {},
    create: {
      id: 'ORD-8820', userId: customer.id, customerName: 'Lê Thị Hồng', customerPhone: '0912987654',
      customerAddress: '456 Lê Duẩn, Thanh Khê, Đà Nẵng', totalAmount: p8.price, status: 'COMPLETED', note: 'Giày size 41',
      createdAt: new Date('2026-02-28T07:15:00Z'),
      items: { create: [{ productId: p8.id, productName: p8.name, unitPrice: p8.price, quantity: 1, selectedSize: '41', lineTotal: p8.price }] },
    },
  });

  // Welcome notifications
  if ((await prisma.notification.count({ where: { userId: customer.id } })) === 0) {
    await prisma.notification.createMany({
      data: [
        { userId: customer.id, title: 'Chào mừng đến với BadmintonShop!', message: 'Khám phá hàng ngàn mẫu vợt, giày & phụ kiện cầu lông chính hãng ngay hôm nay.', type: 'SYSTEM' },
        { userId: customer.id, title: 'Ưu đãi đan cước miễn phí 2026 🔥', message: 'Miễn phí đan cước Yonex Exbolt 65 khi đặt mua Vợt Yonex Astrox bất kỳ.', type: 'PROMOTION', isRead: true },
      ],
    });
  }

  // Sample reviews
  if ((await prisma.review.count()) === 0) {
    await prisma.review.createMany({
      data: [
        {
          productId: 'p1',
          userId: customer.id,
          rating: 5.0,
          comment: 'Vợt tấn công quá đỉnh, thân cứng đập smash cắm sạt vạch. Căng cước Exbolt 65 nổ tiếng vang giòn tan!',
          stringUsed: 'Yonex Exbolt 65 - 11kg (24 lbs)',
        },
        {
          productId: 'p8',
          userId: customer.id,
          rating: 4.9,
          comment: 'Giày êm chân, bám sân rất chắc khi di chuyển ngang và bật nhảy.',
          stringUsed: 'Size 41',
        },
      ],
    });
  }

  console.log('✅ Seed done.');
  console.log(`   Admin:    ${admin.email} / admin123`);
  console.log(`   Customer: ${customer.email} / 123456`);
}

main()
  .catch((e) => { console.error(e); process.exit(1); })
  .finally(() => prisma.$disconnect());
